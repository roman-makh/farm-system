package com.farm.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
/** Культура справочника; связь с посевами не разрешает каскадное удаление. */
@Entity @Table(name = "crops")
public class Crop {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Укажите название") @Size(max = 100, message = "Название: не более 100 символов")
    @Column(nullable = false, length = 100)
    private String name;
    @NotBlank(message = "Укажите тип культуры") @Size(max = 50, message = "Тип: не более 50 символов")
    @Column(nullable = false, length = 50)
    private String type;
    @OneToMany(mappedBy = "crop")
    private java.util.List<Planting> plantings = new java.util.ArrayList<>();
    public java.util.List<Planting> getPlantings() { return java.util.Collections.unmodifiableList(plantings); }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String value) { name = value == null ? null : value.strip(); }
    public String getType() { return type; }
    public void setType(String value) { type = value == null ? null : value.strip(); }
}
