package com.farm.service;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
/**
 * Параметры поиска посевов и урожая; начальная дата не может превышать конечную.
 */
public class ProductionFilter extends SearchFilter {
    /**
     * Идентификатор участка.
     */
    private Long landPlotId;
    /**
     * Идентификатор культуры.
     */
    private Long cropId;
    /**
     * Начальная дата диапазона.
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;
    /**
     * Конечная дата диапазона.
     */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     */
    public ProductionFilter() { setSort("id"); }
    /**
     * Возвращает идентификатор участка.
     * @return идентификатор участка
     */
    public Long getLandPlotId() { return landPlotId; }
    /**
     * Устанавливает идентификатор участка.
     * @param value идентификатор участка
     */
    public void setLandPlotId(Long value) { landPlotId = value; }
    /**
     * Возвращает идентификатор культуры.
     * @return идентификатор культуры
     */
    public Long getCropId() { return cropId; }
    /**
     * Устанавливает идентификатор культуры.
     * @param value идентификатор культуры
     */
    public void setCropId(Long value) { cropId = value; }
    /**
     * Возвращает начальная дата диапазона.
     * @return начальная дата диапазона
     */
    public LocalDate getFromDate() { return fromDate; }
    /**
     * Устанавливает начальная дата диапазона.
     * @param value начальная дата диапазона
     */
    public void setFromDate(LocalDate value) { fromDate = value; }
    /**
     * Возвращает конечная дата диапазона.
     * @return конечная дата диапазона
     */
    public LocalDate getToDate() { return toDate; }
    /**
     * Устанавливает конечная дата диапазона.
     * @param value конечная дата диапазона
     */
    public void setToDate(LocalDate value) { toDate = value; }
    /**
     * Проверяет, что начало диапазона не превышает его конец.
     * @return true, если проверяемое условие выполнено; иначе false
     */
    @AssertTrue(message = "Начальная дата не может быть позже конечной")
    public boolean isRangeValid() { return fromDate == null || toDate == null || !fromDate.isAfter(toDate); }
}
