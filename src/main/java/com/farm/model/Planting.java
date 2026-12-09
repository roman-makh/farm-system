package com.farm.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;
/** Посев с обязательными участком, культурой и датой; урожай имеет независимый жизненный цикл. */
@Entity @Table(name = "plantings")
public class Planting {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "land_plot_id", nullable = false)
    private LandPlot landPlot;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;
    @Column(name = "planting_date", nullable = false)
    private LocalDate plantingDate;
    @OneToMany(mappedBy = "planting")
    private List<Harvest> harvests = new ArrayList<>();
    public Long getId() { return id; }
    public LandPlot getLandPlot() { return landPlot; }
    public void setLandPlot(LandPlot value) { landPlot = value; }
    public Crop getCrop() { return crop; }
    public void setCrop(Crop value) { crop = value; }
    public LocalDate getPlantingDate() { return plantingDate; }
    public void setPlantingDate(LocalDate value) { plantingDate = value; }
    public List<Harvest> getHarvests() { return Collections.unmodifiableList(harvests); }
}
