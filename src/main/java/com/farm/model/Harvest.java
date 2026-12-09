package com.farm.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
/** Сбор урожая для одного посева; масса хранится в килограммах с двумя десятичными знаками. */
@Entity @Table(name = "harvests")
public class Harvest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "planting_id", nullable = false)
    private Planting planting;
    @Column(name = "harvest_date", nullable = false)
    private LocalDate harvestDate;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal weight;
    public Long getId() { return id; }
    public Planting getPlanting() { return planting; }
    public void setPlanting(Planting value) { planting = value; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public void setHarvestDate(LocalDate value) { harvestDate = value; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal value) { weight = value; }
}
