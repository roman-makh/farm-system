package com.farm.service;
/**
 * Обозначает конфликт нормализованной почты, включая нарушение UNIQUE при сохранении.
 */
public class DuplicateEmailException extends RuntimeException {
    /**
     * Создаёт исключение с сообщением о нарушении операции.
     */
    public DuplicateEmailException() { super("Пользователь с такой почтой уже зарегистрирован"); }
}
