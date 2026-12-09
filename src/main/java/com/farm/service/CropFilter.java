package com.farm.service;
import jakarta.validation.constraints.Size;
/** Объединяет поиск по названию с точным типом культуры. */
public class CropFilter extends SearchFilter {
    @Size(max = 50, message = "Тип: не более 50 символов")
    private String type = "";
    public String getType() { return type; }
    public void setType(String value) { type = value == null ? "" : value.strip(); }
}
