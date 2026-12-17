package com.farm.service;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
/**
 * Фильтры участка по статусу и включительному диапазону положительной площади.
 */
public class LandPlotFilter extends SearchFilter {
    /** Создаёт объект с исходными значениями полей. */
    public LandPlotFilter() {}

    /**
     * Статус участка.
     */
    @Pattern(regexp = "|свободен|используется", message = "Выберите допустимый статус")
    private String status = "";
    /**
     * Минимальная площадь в гектарах.
     */
    @DecimalMin(value = "0.01", message = "Минимальная площадь должна быть больше нуля")
    @Digits(integer = 8, fraction = 2, message = "Некорректная минимальная площадь")
    private BigDecimal minArea;
    /**
     * Максимальная площадь в гектарах.
     */
    @DecimalMin(value = "0.01", message = "Максимальная площадь должна быть больше нуля")
    @Digits(integer = 8, fraction = 2, message = "Некорректная максимальная площадь")
    private BigDecimal maxArea;
    /**
     * Проверяет, что начало диапазона не превышает его конец.
     * @return true, если проверяемое условие выполнено; иначе false
     */
    @AssertTrue(message = "Минимальная площадь не может превышать максимальную")
    public boolean isRangeValid() { return minArea == null || maxArea == null || minArea.compareTo(maxArea) <= 0; }
    /**
     * Возвращает статус участка.
     * @return статус участка
     */
    public String getStatus() { return status; }
    /**
     * Устанавливает статус участка.
     * @param value статус участка
     */
    public void setStatus(String value) { status = value == null ? "" : value.strip(); }
    /**
     * Возвращает минимальная площадь в гектарах.
     * @return минимальная площадь в гектарах
     */
    public BigDecimal getMinArea() { return minArea; }
    /**
     * Устанавливает минимальная площадь в гектарах.
     * @param value минимальная площадь в гектарах
     */
    public void setMinArea(BigDecimal value) { minArea = value; }
    /**
     * Возвращает максимальная площадь в гектарах.
     * @return максимальная площадь в гектарах
     */
    public BigDecimal getMaxArea() { return maxArea; }
    /**
     * Устанавливает максимальная площадь в гектарах.
     * @param value максимальная площадь в гектарах
     */
    public void setMaxArea(BigDecimal value) { maxArea = value; }
}
