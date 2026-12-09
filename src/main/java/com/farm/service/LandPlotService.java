package com.farm.service;
import com.farm.model.LandPlot;
import com.farm.repository.LandPlotRepository;
import jakarta.validation.Valid;
import java.util.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
/** Объединяет фильтры участков и защищает изменение и удаление связанных данных. */
@Service @Validated @Transactional(readOnly = true)
public class LandPlotService {
    private final LandPlotRepository repository;
    private final com.farm.repository.PlantingRepository plantings;
    public LandPlotService(LandPlotRepository repository, com.farm.repository.PlantingRepository plantings) { this.repository = repository; this.plantings = plantings; }
    public static final Set<String> SORT_FIELDS = Set.of("name", "area", "location", "status");
    /** Объединяет заданные фильтры и применяет только разрешённую сортировку. */
    public List<LandPlot> search(@Valid LandPlotFilter filter) {
        if (!SORT_FIELDS.contains(filter.getSort())) throw new IllegalArgumentException("Некорректное поле сортировки");
        return repository.findAll((root, query, cb) -> {
            var terms = new ArrayList<Predicate>();
            // PostgreSQL C locale does not lowercase Cyrillic; translate it explicitly.
            if (!filter.getName().isEmpty()) terms.add(cb.gt(cb.locate(cb.lower(cb.function("translate", String.class, root.get("name"), cb.literal("АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"), cb.literal("абвгдеёжзийклмнопрстуфхцчшщъыьэюя"))), filter.getName().toLowerCase(Locale.ROOT)), 0));
            if (!filter.getStatus().isEmpty()) terms.add(cb.equal(root.get("status"), filter.getStatus()));
            if (filter.getMinArea() != null) terms.add(cb.ge(root.get("area"), filter.getMinArea()));
            if (filter.getMaxArea() != null) terms.add(cb.le(root.get("area"), filter.getMaxArea()));
            return cb.and(terms.toArray(Predicate[]::new));
        }, Sort.by(Sort.Direction.fromString(filter.getDirection()), filter.getSort()).and(Sort.by("id")));
    }
    /** Возвращает варианты выбора связанной сущности в стабильном порядке для HTML-форм. */
    public List<LandPlot> choices() { return repository.findAll(Sort.by("name", "id")); }
    /** Возвращает запись по id или сообщает об её отсутствии. */
    public LandPlot get(Long id) { return repository.findById(id).orElseThrow(RecordNotFoundException::new); }
    /** Создаёт запись после проверки формы; изменение разрешено только ADMIN. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void create(@Valid LandPlot input) { repository.save(input); }
    /** Изменяет существующую запись с проверкой бизнес-ограничений; отсутствие записи считается ошибкой. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void update(Long id, @Valid LandPlot input) {
        var current = get(id);
        current.setName(input.getName());
        current.setArea(input.getArea());
        current.setLocation(input.getLocation());
        current.setStatus(input.getStatus());
    }
    /** Удаляет запись только ADMIN; наличие зависимостей отклоняется без каскадного удаления. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void delete(Long id) {
        var current = get(id);
        if (plantings.existsByLandPlotId(id)) throw new BusinessRuleException("Нельзя удалить участок: с ним связан посев");
        repository.delete(current); repository.flush();
    }
}
