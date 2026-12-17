package com.farm.repository;
import com.farm.model.LandPlot;
import org.springframework.data.jpa.repository.*;
/**
 * Выполняет JPA-запросы участков, спецификации фильтров и сумму площади в PostgreSQL.
 */
public interface LandPlotRepository extends JpaRepository<LandPlot, Long>, JpaSpecificationExecutor<LandPlot> {
    /**
     * Вычисляет общую площадь участков; при отсутствии записей возвращает ноль.
     * @return результат выборки с учётом условий метода
     */
    @Query("select coalesce(sum(e.area), 0) from LandPlot e")
    java.math.BigDecimal sumArea();
    /**
     * Проекция названия, площади и статуса земельного участка.
     */
    interface AreaRow {
        /**
         * Возвращает название.
         * @return название
         */
        String getName();
        /**
         * Возвращает площадь участка в гектарах.
         * @return площадь участка в гектарах
         */
        java.math.BigDecimal getArea();
        /**
         * Возвращает статус участка.
         * @return статус участка
         */
        String getStatus();
    }
    /**
     * Выбирает названия, площади и статусы участков для диаграмм.
     * @return результат выборки с учётом условий метода
     */
    @Query("select e.name as name, e.area as area, e.status as status from LandPlot e order by e.area desc, e.id")
    java.util.List<AreaRow> findAreasForStatistics();
}
