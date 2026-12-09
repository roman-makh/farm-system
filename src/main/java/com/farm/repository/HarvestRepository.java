package com.farm.repository;
import com.farm.model.Harvest;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
/** Хранит урожай, проверяет связанные даты и загружает связи для HTML при отключённом Open Session in View. */
public interface HarvestRepository extends JpaRepository<Harvest, Long>, JpaSpecificationExecutor<Harvest> {
    boolean existsByPlantingId(Long id);
    boolean existsByPlantingIdAndHarvestDateBefore(Long id, LocalDate date);
    @EntityGraph(attributePaths = {"planting.landPlot", "planting.crop"})
    java.util.List<Harvest> findAll(org.springframework.data.jpa.domain.Specification<Harvest> spec, org.springframework.data.domain.Sort sort);
    @EntityGraph(attributePaths = {"planting.landPlot", "planting.crop"})
    java.util.List<Harvest> findAll(org.springframework.data.domain.Sort sort);
    @EntityGraph(attributePaths = {"planting.landPlot", "planting.crop"})
    java.util.Optional<Harvest> findById(Long id);
    @Query("select coalesce(sum(e.weight), 0) from Harvest e")
    java.math.BigDecimal sumWeight();
}
