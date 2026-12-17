package com.farm.service;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
/**
 * Принимает только идентификаторы родителей и дату; существование связей проверяет сервис.
 */
public class PlantingForm {
    /** Создаёт объект с исходными значениями полей. */
    public PlantingForm() {}

    /**
     * Идентификатор участка.
     */
    @NotNull(message = "Выберите участок")
    private Long landPlotId;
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
     * Идентификатор культуры.
     */
    @NotNull(message = "Выберите культуру")
    private Long cropId;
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
     * Дата посева.
     */
    @NotNull(message = "Укажите дату посева")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate plantingDate;
    /**
     * Возвращает дата посева.
     * @return дата посева
     */
    public LocalDate getPlantingDate() { return plantingDate; }
    /**
     * Устанавливает дата посева.
     * @param value дата посева
     */
    public void setPlantingDate(LocalDate value) { plantingDate = value; }
    /**
     * Копирует данные сущности в форму редактирования.
     * @param value исходная сущность
     * @return результат выборки с учётом условий метода
     */
    public static PlantingForm from(com.farm.model.Planting value) {
        var form = new PlantingForm(); form.setLandPlotId(value.getLandPlot().getId()); form.setCropId(value.getCrop().getId()); form.setPlantingDate(value.getPlantingDate()); return form;
    }
}
