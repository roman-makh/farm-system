package com.farm.service;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
/** Принимает только идентификаторы родителей и дату; существование связей проверяет сервис. */
public class PlantingForm {
    @NotNull(message = "Выберите участок")
    private Long landPlotId;
    public Long getLandPlotId() { return landPlotId; }
    public void setLandPlotId(Long value) { landPlotId = value; }
    @NotNull(message = "Выберите культуру")
    private Long cropId;
    public Long getCropId() { return cropId; }
    public void setCropId(Long value) { cropId = value; }
    @NotNull(message = "Укажите дату посева")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate plantingDate;
    public LocalDate getPlantingDate() { return plantingDate; }
    public void setPlantingDate(LocalDate value) { plantingDate = value; }
    public static PlantingForm from(com.farm.model.Planting value) {
        var form = new PlantingForm(); form.setLandPlotId(value.getLandPlot().getId()); form.setCropId(value.getCrop().getId()); form.setPlantingDate(value.getPlantingDate()); return form;
    }
}
