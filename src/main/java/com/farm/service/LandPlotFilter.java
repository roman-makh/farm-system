package com.farm.service;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
/** Фильтры участка по статусу и включительному диапазону положительной площади. */
public class LandPlotFilter extends SearchFilter {
    @Pattern(regexp = "|свободен|используется", message = "Выберите допустимый статус")
    private String status = "";
    @DecimalMin(value = "0.01", message = "Минимальная площадь должна быть больше нуля")
    @Digits(integer = 8, fraction = 2, message = "Некорректная минимальная площадь")
    private BigDecimal minArea;
    @DecimalMin(value = "0.01", message = "Максимальная площадь должна быть больше нуля")
    @Digits(integer = 8, fraction = 2, message = "Некорректная максимальная площадь")
    private BigDecimal maxArea;
    @AssertTrue(message = "Минимальная площадь не может превышать максимальную")
    public boolean isRangeValid() { return minArea == null || maxArea == null || minArea.compareTo(maxArea) <= 0; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value == null ? "" : value.strip(); }
    public BigDecimal getMinArea() { return minArea; }
    public void setMinArea(BigDecimal value) { minArea = value; }
    public BigDecimal getMaxArea() { return maxArea; }
    public void setMaxArea(BigDecimal value) { maxArea = value; }
}
