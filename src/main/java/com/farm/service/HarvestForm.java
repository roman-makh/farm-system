package com.farm.service;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
/**
 * Проверяет обязательность посева, даты и положительной массы с точностью NUMERIC(12,2).
 */
public class HarvestForm {
    /** Создаёт объект с исходными значениями полей. */
    public HarvestForm() {}

    /**
     * Идентификатор посева.
     */
    @NotNull(message = "Выберите посев")
    private Long plantingId;
    /**
     * Возвращает идентификатор посева.
     * @return идентификатор посева
     */
    public Long getPlantingId() { return plantingId; }
    /**
     * Устанавливает идентификатор посева.
     * @param value идентификатор посева
     */
    public void setPlantingId(Long value) { plantingId = value; }
    /**
     * Дата сбора урожая.
     */
    @NotNull(message = "Укажите дату сбора")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate harvestDate;
    /**
     * Возвращает дата сбора урожая.
     * @return дата сбора урожая
     */
    public LocalDate getHarvestDate() { return harvestDate; }
    /**
     * Устанавливает дата сбора урожая.
     * @param value дата сбора урожая
     */
    public void setHarvestDate(LocalDate value) { harvestDate = value; }
    /**
     * Масса урожая в килограммах.
     */
    @NotNull(message = "Укажите массу урожая")
    @DecimalMin(value = "0.01", message = "Масса должна быть больше нуля")
    @Digits(integer = 10, fraction = 2, message = "Масса: до 10 цифр до точки и до 2 после")
    private BigDecimal weight;
    /**
     * Возвращает масса урожая в килограммах.
     * @return масса урожая в килограммах
     */
    public BigDecimal getWeight() { return weight; }
    /**
     * Устанавливает масса урожая в килограммах.
     * @param value масса урожая в килограммах
     */
    public void setWeight(BigDecimal value) { weight = value; }
    /**
     * Копирует данные сущности в форму редактирования.
     * @param value исходная сущность
     * @return результат выборки с учётом условий метода
     */
    public static HarvestForm from(com.farm.model.Harvest value) {
        var form = new HarvestForm(); form.setPlantingId(value.getPlanting().getId()); form.setHarvestDate(value.getHarvestDate()); form.setWeight(value.getWeight()); return form;
    }
}
