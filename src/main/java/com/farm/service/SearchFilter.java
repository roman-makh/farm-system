package com.farm.service;
import jakarta.validation.constraints.*;
/**
 * Общие параметры буквального поиска по названию и направления сортировки; поле сортировки проверяет сервис.
 */
public class SearchFilter {
    /** Создаёт объект с исходными значениями полей. */
    public SearchFilter() {}

    /**
     * Название.
     */
    @Size(max = 100, message = "Поисковый запрос: не более 100 символов")
    private String name = "";
    /**
     * Поле сортировки.
     */
    private String sort = "name";
    /**
     * Направление сортировки.
     */
    @Pattern(regexp = "asc|desc", message = "Некорректное направление сортировки")
    private String direction = "asc";
    /**
     * Возвращает название.
     * @return название
     */
    public String getName() { return name; }
    /**
     * Устанавливает название.
     * @param value название
     */
    public void setName(String value) { name = value == null ? "" : value.strip(); }
    /**
     * Возвращает поле сортировки.
     * @return поле сортировки
     */
    public String getSort() { return sort; }
    /**
     * Устанавливает поле сортировки.
     * @param value поле сортировки
     */
    public void setSort(String value) { sort = value; }
    /**
     * Возвращает направление сортировки.
     * @return направление сортировки
     */
    public String getDirection() { return direction; }
    /**
     * Устанавливает направление сортировки.
     * @param value направление сортировки
     */
    public void setDirection(String value) { direction = value; }
}
