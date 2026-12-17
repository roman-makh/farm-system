package com.farm.service;
/**
 * Обозначает отсутствие запрошенной записи; MVC преобразует исключение в HTML с кодом 404.
 */
public class RecordNotFoundException extends RuntimeException {
    /**
     * Создаёт исключение с сообщением о нарушении операции.
     */
    public RecordNotFoundException() { super("Запись не найдена. Возможно, она уже удалена."); }
}
