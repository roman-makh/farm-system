package com.farm.service;
/** Передаёт понятное нарушение бизнес-правила и необязательное имя поля для HTML-формы. */
public class BusinessRuleException extends RuntimeException {
    private final String field;
    public BusinessRuleException(String message) { this(null, message); }
    public BusinessRuleException(String field, String message) { super(message); this.field = field; }
    public String getField() { return field; }
}
