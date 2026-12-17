package com.farm.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
/**
 * Сбор урожая для одного посева; масса хранится в килограммах с двумя десятичными знаками.
 */
@Entity @Table(name = "harvests")
public class Harvest {
    /** Создаёт объект с исходными значениями полей. */
    public Harvest() {}

    /**
     * Идентификатор записи.
     */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Посев.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "planting_id", nullable = false)
    private Planting planting;
    /**
     * Дата сбора урожая.
     */
    @Column(name = "harvest_date", nullable = false)
    private LocalDate harvestDate;
    /**
     * Масса урожая в килограммах.
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal weight;
    /**
     * Возвращает идентификатор записи.
     * @return идентификатор записи
     */
    public Long getId() { return id; }
    /**
     * Возвращает посев.
     * @return посев
     */
    public Planting getPlanting() { return planting; }
    /**
     * Устанавливает посев.
     * @param value посев
     */
    public void setPlanting(Planting value) { planting = value; }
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
     * Возвращает масса урожая в килограммах.
     * @return масса урожая в килограммах
     */
    public BigDecimal getWeight() { return weight; }
    /**
     * Устанавливает масса урожая в килограммах.
     * @param value масса урожая в килограммах
     */
    public void setWeight(BigDecimal value) { weight = value; }
}
