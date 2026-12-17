package com.farm.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;
/**
 * Посев с обязательными участком, культурой и датой; урожай имеет независимый жизненный цикл.
 */
@Entity @Table(name = "plantings")
public class Planting {
    /** Создаёт объект с исходными значениями полей. */
    public Planting() {}

    /**
     * Идентификатор записи.
     */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Земельный участок.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "land_plot_id", nullable = false)
    private LandPlot landPlot;
    /**
     * Культура.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;
    /**
     * Дата посева.
     */
    @Column(name = "planting_date", nullable = false)
    private LocalDate plantingDate;
    /**
     * Доступ к урожаю.
     */
    @OneToMany(mappedBy = "planting")
    private List<Harvest> harvests = new ArrayList<>();
    /**
     * Возвращает идентификатор записи.
     * @return идентификатор записи
     */
    public Long getId() { return id; }
    /**
     * Возвращает земельный участок.
     * @return земельный участок
     */
    public LandPlot getLandPlot() { return landPlot; }
    /**
     * Устанавливает земельный участок.
     * @param value земельный участок
     */
    public void setLandPlot(LandPlot value) { landPlot = value; }
    /**
     * Возвращает культура.
     * @return культура
     */
    public Crop getCrop() { return crop; }
    /**
     * Устанавливает культура.
     * @param value культура
     */
    public void setCrop(Crop value) { crop = value; }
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
     * Возвращает доступ к урожаю.
     * @return доступ к урожаю
     */
    public List<Harvest> getHarvests() { return Collections.unmodifiableList(harvests); }
}
