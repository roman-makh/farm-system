package com.farm.repository;
import com.farm.model.Crop;
import org.springframework.data.jpa.repository.*;
/**
 * Выполняет JPA-запросы культур и получает существующие типы для фильтра.
 */
public interface CropRepository extends JpaRepository<Crop, Long>, JpaSpecificationExecutor<Crop> {
    /**
     * Выбирает различные типы культур в алфавитном порядке.
     * @return результат выборки с учётом условий метода
     */
    @org.springframework.data.jpa.repository.Query("select distinct c.type from Crop c order by c.type")
    java.util.List<String> findTypes();
}
