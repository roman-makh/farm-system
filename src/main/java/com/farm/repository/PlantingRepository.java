package com.farm.repository;
import com.farm.model.Planting;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
/** Хранит посевы, проверяет зависимости и предоставляет блокировку строки для согласования дат. */
public interface PlantingRepository extends JpaRepository<Planting, Long>, JpaSpecificationExecutor<Planting> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Planting p where p.id = :id")
    Optional<Planting> lockById(@Param("id") Long id);
    boolean existsByLandPlotId(Long id);
    boolean existsByCropId(Long id);
    @EntityGraph(attributePaths = {"landPlot", "crop"})
    java.util.List<Planting> findAll(org.springframework.data.jpa.domain.Specification<Planting> spec, org.springframework.data.domain.Sort sort);
    @EntityGraph(attributePaths = {"landPlot", "crop"})
    java.util.List<Planting> findAll(org.springframework.data.domain.Sort sort);
    @EntityGraph(attributePaths = {"landPlot", "crop"})
    java.util.Optional<Planting> findById(Long id);
}
