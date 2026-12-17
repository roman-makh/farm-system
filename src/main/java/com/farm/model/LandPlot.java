package com.farm.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
/**
 * Земельный участок с площадью в гектарах; связанные посевы не удаляются каскадно.
 */
@Entity @Table(name = "land_plots")
public class LandPlot {
    /** Создаёт объект с исходными значениями полей. */
    public LandPlot() {}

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
     * Площадь участка в гектарах.
     */
    @NotNull(message = "Укажите площадь") @DecimalMin(value = "0.01", message = "Площадь должна быть больше нуля") @Digits(integer = 8, fraction = 2, message = "Площадь: до 8 цифр перед запятой и до 2 после")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal area;
    /**
     * Расположение участка.
     */
    @NotBlank(message = "Укажите расположение") @Size(max = 255, message = "Расположение: не более 255 символов")
    @Column(nullable = false, length = 255)
    private String location;
    /**
     * Статус участка.
     */
    @NotBlank(message = "Выберите статус") @Pattern(regexp = "свободен|используется", message = "Допустимые статусы: свободен, используется")
    @Column(nullable = false, length = 30)
    private String status;
    /**
     * Доступ к посевам.
     */
    @OneToMany(mappedBy = "landPlot")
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
     * Возвращает площадь участка в гектарах.
     * @return площадь участка в гектарах
     */
    public BigDecimal getArea() { return area; }
    /**
     * Устанавливает площадь участка в гектарах.
     * @param value площадь участка в гектарах
     */
    public void setArea(BigDecimal value) { area = value; }
    /**
     * Возвращает расположение участка.
     * @return расположение участка
     */
    public String getLocation() { return location; }
    /**
     * Устанавливает расположение участка.
     * @param value расположение участка
     */
    public void setLocation(String value) { location = value == null ? null : value.strip(); }
    /**
     * Возвращает статус участка.
     * @return статус участка
     */
    public String getStatus() { return status; }
    /**
     * Устанавливает статус участка.
     * @param value статус участка
     */
    public void setStatus(String value) { status = value == null ? null : value.strip(); }
}
