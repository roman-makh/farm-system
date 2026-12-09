package com.farm.service;
import jakarta.persistence.criteria.*;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
/** Строит параметризованный поиск по участку или культуре с совместными фильтрами и разрешённой сортировкой. */
final class ProductionSearch {
    private ProductionSearch() {}
    static Sort sort(ProductionFilter filter, Set<String> allowed) {
        if (!allowed.contains(filter.getSort())) throw new IllegalArgumentException("Некорректное поле сортировки");
        return Sort.by(Sort.Direction.fromString(filter.getDirection()), filter.getSort()).and(Sort.by("id"));
    }
    private static Expression<String> lower(CriteriaBuilder cb, Expression<String> name) {
        return cb.lower(cb.function("translate", String.class, name,
            cb.literal("АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"), cb.literal("абвгдеёжзийклмнопрстуфхцчшщъыьэюя")));
    }
    static <T> Specification<T> specification(ProductionFilter filter, boolean harvest) {
        return (root, query, cb) -> {
            Path<?> planting = harvest ? root.get("planting") : root;
            var terms = new ArrayList<Predicate>();
            if (!filter.getName().isEmpty()) {
                String name = filter.getName().toLowerCase(Locale.ROOT);
                terms.add(cb.or(cb.gt(cb.locate(lower(cb, planting.get("landPlot").get("name")), name), 0),
                    cb.gt(cb.locate(lower(cb, planting.get("crop").get("name")), name), 0)));
            }
            if (!harvest && filter.getLandPlotId() != null) terms.add(cb.equal(planting.get("landPlot").get("id"), filter.getLandPlotId()));
            if (filter.getCropId() != null) terms.add(cb.equal(planting.get("crop").get("id"), filter.getCropId()));
            Path<java.time.LocalDate> date = root.get(harvest ? "harvestDate" : "plantingDate");
            if (filter.getFromDate() != null) terms.add(cb.greaterThanOrEqualTo(date, filter.getFromDate()));
            if (filter.getToDate() != null) terms.add(cb.lessThanOrEqualTo(date, filter.getToDate()));
            return cb.and(terms.toArray(Predicate[]::new));
        };
    }
}
