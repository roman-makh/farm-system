package com.farm.repository;
import com.farm.model.Planting;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
/**
 * Хранит посевы, проверяет зависимости и предоставляет блокировку строки для согласования дат.
 */
public interface PlantingRepository extends JpaRepository<Planting, Long>, JpaSpecificationExecutor<Planting> {
    /**
     * Получает посев по идентификатору с пессимистической блокировкой записи.
     * @param id идентификатор записи
     * @return результат выборки с учётом условий метода
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Planting p where p.id = :id")
    Optional<Planting> lockById(@Param("id") Long id);
    /**
     * Проверяет наличие посевов на указанном участке.
     * @param id идентификатор записи
     * @return true, если проверяемое условие выполнено; иначе false
     */
    boolean existsByLandPlotId(Long id);
    /**
     * Проверяет наличие посевов указанной культуры.
     * @param id идентификатор записи
     * @return true, если проверяемое условие выполнено; иначе false
     */
    boolean existsByCropId(Long id);
    /**
     * Выбирает записи в заданном порядке с необходимыми связями.
     * @param spec условия выборки JPA
     * @param sort поле сортировки
     * @return результат выборки с учётом условий метода
     */
    @EntityGraph(attributePaths = {"landPlot", "crop"})
    java.util.List<Planting> findAll(org.springframework.data.jpa.domain.Specification<Planting> spec, org.springframework.data.domain.Sort sort);
    /**
     * Выбирает записи в заданном порядке с необходимыми связями.
     * @param sort поле сортировки
     * @return результат выборки с учётом условий метода
     */
    @EntityGraph(attributePaths = {"landPlot", "crop"})
    java.util.List<Planting> findAll(org.springframework.data.domain.Sort sort);
    /**
     * Загружает запись и связи, необходимые для HTML-представления.
     * @param id идентификатор записи
     * @return результат выборки с учётом условий метода
     */
    @EntityGraph(attributePaths = {"landPlot", "crop"})
    java.util.Optional<Planting> findById(Long id);
}
