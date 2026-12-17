package com.farm.repository;
import com.farm.model.Harvest;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.*;
/**
 * Хранит урожай, проверяет связанные даты и загружает связи для HTML при отключённом Open Session in View.
 */
public interface HarvestRepository extends JpaRepository<Harvest, Long>, JpaSpecificationExecutor<Harvest> {
    /**
     * Проверяет наличие урожая указанного посева.
     * @param id идентификатор записи
     * @return true, если проверяемое условие выполнено; иначе false
     */
    boolean existsByPlantingId(Long id);
    /**
     * Проверяет наличие урожая посева, собранного раньше указанной даты.
     * @param id идентификатор записи
     * @param date дата для проверки
     * @return true, если проверяемое условие выполнено; иначе false
     */
    boolean existsByPlantingIdAndHarvestDateBefore(Long id, LocalDate date);
    /**
     * Выбирает записи в заданном порядке с необходимыми связями.
     * @param spec условия выборки JPA
     * @param sort поле сортировки
     * @return результат выборки с учётом условий метода
     */
    @EntityGraph(attributePaths = {"planting.landPlot", "planting.crop"})
    java.util.List<Harvest> findAll(org.springframework.data.jpa.domain.Specification<Harvest> spec, org.springframework.data.domain.Sort sort);
    /**
     * Выбирает записи в заданном порядке с необходимыми связями.
     * @param sort поле сортировки
     * @return результат выборки с учётом условий метода
     */
    @EntityGraph(attributePaths = {"planting.landPlot", "planting.crop"})
    java.util.List<Harvest> findAll(org.springframework.data.domain.Sort sort);
    /**
     * Загружает запись и связи, необходимые для HTML-представления.
     * @param id идентификатор записи
     * @return результат выборки с учётом условий метода
     */
    @EntityGraph(attributePaths = {"planting.landPlot", "planting.crop"})
    java.util.Optional<Harvest> findById(Long id);
    /**
     * Вычисляет общую массу урожая; при отсутствии записей возвращает ноль.
     * @return результат выборки с учётом условий метода
     */
    @Query("select coalesce(sum(e.weight), 0) from Harvest e")
    java.math.BigDecimal sumWeight();
    /**
     * Проекция названия культуры и суммарной массы её урожая.
     */
    interface CropWeight {
        /**
         * Возвращает название.
         * @return название
         */
        String getName();
        /**
         * Возвращает масса урожая в килограммах.
         * @return масса урожая в килограммах
         */
        java.math.BigDecimal getWeight();
    }
    /**
     * Суммирует массу урожая отдельно для каждой культуры.
     * @return результат выборки с учётом условий метода
     */
    @Query("select c.name as name, sum(h.weight) as weight from Harvest h join h.planting p join p.crop c group by c.id, c.name order by sum(h.weight) desc, c.id")
    java.util.List<CropWeight> sumWeightByCrop();
}
