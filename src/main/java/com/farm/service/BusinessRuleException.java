package com.farm.service;
/**
 * Передаёт понятное нарушение бизнес-правила и необязательное имя поля для HTML-формы.
 */
public class BusinessRuleException extends RuntimeException {
    /**
     * Имя поля формы с ошибкой.
     */
    private final String field;
    /**
     * Создаёт исключение с сообщением о нарушении операции.
     * @param message сообщение о нарушении бизнес-правила
     */
    public BusinessRuleException(String message) { this(null, message); }
    /**
     * Создаёт исключение с сообщением о нарушении операции.
     * @param field имя поля формы с ошибкой
     * @param message сообщение о нарушении бизнес-правила
     */
    public BusinessRuleException(String field, String message) { super(message); this.field = field; }
    /**
     * Возвращает имя поля формы с ошибкой.
     * @return имя поля формы с ошибкой
     */
    public String getField() { return field; }
}
