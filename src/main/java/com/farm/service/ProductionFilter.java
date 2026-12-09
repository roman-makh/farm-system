package com.farm.service;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
/** Параметры поиска посевов и урожая; начальная дата не может превышать конечную. */
public class ProductionFilter extends SearchFilter {
    private Long landPlotId;
    private Long cropId;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fromDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate toDate;
    public ProductionFilter() { setSort("id"); }
    public Long getLandPlotId() { return landPlotId; }
    public void setLandPlotId(Long value) { landPlotId = value; }
    public Long getCropId() { return cropId; }
    public void setCropId(Long value) { cropId = value; }
    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate value) { fromDate = value; }
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate value) { toDate = value; }
    @AssertTrue(message = "Начальная дата не может быть позже конечной")
    public boolean isRangeValid() { return fromDate == null || toDate == null || !fromDate.isAfter(toDate); }
}
