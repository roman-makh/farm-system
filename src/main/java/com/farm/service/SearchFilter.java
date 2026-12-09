package com.farm.service;
import jakarta.validation.constraints.*;
/** Общие параметры буквального поиска по названию и направления сортировки; поле сортировки проверяет сервис. */
public class SearchFilter {
    @Size(max = 100, message = "Поисковый запрос: не более 100 символов")
    private String name = "";
    private String sort = "name";
    @Pattern(regexp = "asc|desc", message = "Некорректное направление сортировки")
    private String direction = "asc";
    public String getName() { return name; }
    public void setName(String value) { name = value == null ? "" : value.strip(); }
    public String getSort() { return sort; }
    public void setSort(String value) { sort = value; }
    public String getDirection() { return direction; }
    public void setDirection(String value) { direction = value; }
}
