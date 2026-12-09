package com.farm.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
/** Земельный участок с площадью в гектарах; связанные посевы не удаляются каскадно. */
@Entity @Table(name = "land_plots")
public class LandPlot {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Укажите название") @Size(max = 100, message = "Название: не более 100 символов")
    @Column(nullable = false, length = 100)
    private String name;
    @NotNull(message = "Укажите площадь") @DecimalMin(value = "0.01", message = "Площадь должна быть больше нуля") @Digits(integer = 8, fraction = 2, message = "Площадь: до 8 цифр перед запятой и до 2 после")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal area;
    @NotBlank(message = "Укажите расположение") @Size(max = 255, message = "Расположение: не более 255 символов")
    @Column(nullable = false, length = 255)
    private String location;
    @NotBlank(message = "Выберите статус") @Pattern(regexp = "свободен|используется", message = "Допустимые статусы: свободен, используется")
    @Column(nullable = false, length = 30)
    private String status;
    @OneToMany(mappedBy = "landPlot")
    private java.util.List<Planting> plantings = new java.util.ArrayList<>();
    public java.util.List<Planting> getPlantings() { return java.util.Collections.unmodifiableList(plantings); }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String value) { name = value == null ? null : value.strip(); }
    public BigDecimal getArea() { return area; }
    public void setArea(BigDecimal value) { area = value; }
    public String getLocation() { return location; }
    public void setLocation(String value) { location = value == null ? null : value.strip(); }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value == null ? null : value.strip(); }
}
