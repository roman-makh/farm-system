package com.farm.service;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
/** Проверяет обязательность посева, даты и положительной массы с точностью NUMERIC(12,2). */
public class HarvestForm {
    @NotNull(message = "Выберите посев")
    private Long plantingId;
    public Long getPlantingId() { return plantingId; }
    public void setPlantingId(Long value) { plantingId = value; }
    @NotNull(message = "Укажите дату сбора")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate harvestDate;
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate value) { harvestDate = value; }
    @NotNull(message = "Укажите массу урожая")
    @DecimalMin(value = "0.01", message = "Масса должна быть больше нуля")
    @Digits(integer = 10, fraction = 2, message = "Масса: до 10 цифр до точки и до 2 после")
    private BigDecimal weight;
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal value) { weight = value; }
    public static HarvestForm from(com.farm.model.Harvest value) {
        var form = new HarvestForm(); form.setPlantingId(value.getPlanting().getId()); form.setHarvestDate(value.getHarvestDate()); form.setWeight(value.getWeight()); return form;
    }
}
