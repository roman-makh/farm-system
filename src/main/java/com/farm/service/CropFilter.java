package com.farm.service;
import jakarta.validation.constraints.Size;
/**
 * Объединяет поиск по названию с точным типом культуры.
 */
public class CropFilter extends SearchFilter {
    /** Создаёт объект с исходными значениями полей. */
    public CropFilter() {}

    /**
     * Тип культуры.
     */
    @Size(max = 50, message = "Тип: не более 50 символов")
    private String type = "";
    /**
     * Возвращает тип культуры.
     * @return тип культуры
     */
    public String getType() { return type; }
    /**
     * Устанавливает тип культуры.
     * @param value тип культуры
     */
    public void setType(String value) { type = value == null ? "" : value.strip(); }
}
