package com.farm.repository;
import com.farm.model.LandPlot;
import org.springframework.data.jpa.repository.*;
/** Выполняет JPA-запросы участков, спецификации фильтров и сумму площади в PostgreSQL. */
public interface LandPlotRepository extends JpaRepository<LandPlot, Long>, JpaSpecificationExecutor<LandPlot> {
    @Query("select coalesce(sum(e.area), 0) from LandPlot e")
    java.math.BigDecimal sumArea();
}
