package com.farm.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
/**
 * Культура справочника; связь с посевами не разрешает каскадное удаление.
 */
@Entity @Table(name = "crops")
public class Crop {
    /** Создаёт объект с исходными значениями полей. */
    public Crop() {}

    /**
     * Идентификатор записи.
     */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * Название.
     */
    @NotBlank(message = "Укажите название") @Size(max = 100, message = "Название: не более 100 символов")
    @Column(nullable = false, length = 100)
    private String name;
    /**
     * Тип культуры.
     */
    @NotBlank(message = "Укажите тип культуры") @Size(max = 50, message = "Тип: не более 50 символов")
    @Column(nullable = false, length = 50)
    private String type;
    /**
     * Доступ к посевам.
     */
    @OneToMany(mappedBy = "crop")
    private java.util.List<Planting> plantings = new java.util.ArrayList<>();
    /**
     * Возвращает доступ к посевам.
     * @return доступ к посевам
     */
    public java.util.List<Planting> getPlantings() { return java.util.Collections.unmodifiableList(plantings); }
    /**
     * Возвращает идентификатор записи.
     * @return идентификатор записи
     */
    public Long getId() { return id; }
    /**
     * Возвращает название.
     * @return название
     */
    public String getName() { return name; }
    /**
     * Устанавливает название.
     * @param value название
     */
    public void setName(String value) { name = value == null ? null : value.strip(); }
    /**
     * Возвращает тип культуры.
     * @return тип культуры
     */
    public String getType() { return type; }
    /**
     * Устанавливает тип культуры.
     * @param value тип культуры
     */
    public void setType(String value) { type = value == null ? null : value.strip(); }
}
