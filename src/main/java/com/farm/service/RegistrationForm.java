package com.farm.service;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
/**
 * Проверяет регистрационные данные и ограничение BCrypt в 72 байта UTF-8.
 */
public class RegistrationForm {
    /** Создаёт объект с исходными значениями полей. */
    public RegistrationForm() {}

    /**
     * ФИО пользователя.
     */
    @NotBlank(message = "Укажите ФИО") @Size(max = 150, message = "ФИО не должно превышать 150 символов")
    private String fullName = "";
    /**
     * Электронная почта.
     */
    @NotBlank(message = "Укажите электронную почту") @Email(message = "Укажите корректный адрес электронной почты")
    @Size(max = 255, message = "Почта не должна превышать 255 символов")
    private String email = "";
    /**
     * Пароль.
     */
    @NotBlank(message = "Укажите пароль") @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
    private String password = "";
    /**
     * Проверяет ограничение BCrypt в 72 байта UTF-8.
     * @return true, если проверяемое условие выполнено; иначе false
     */
    @AssertTrue(message = "Пароль не должен превышать 72 байта UTF-8")
    public boolean isPasswordWithinBcryptLimit() { return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72; }
    /**
     * Возвращает ФИО пользователя.
     * @return ФИО пользователя
     */
    public String getFullName() { return fullName; }
    /**
     * Устанавливает ФИО пользователя.
     * @param value ФИО пользователя
     */
    public void setFullName(String value) { fullName = value == null ? null : value.strip(); }
    /**
     * Возвращает электронная почта.
     * @return электронная почта
     */
    public String getEmail() { return email; }
    /**
     * Устанавливает электронная почта.
     * @param value электронная почта
     */
    public void setEmail(String value) { email = UserService.normalizeEmail(value); }
    /**
     * Возвращает пароль.
     * @return пароль
     */
    public String getPassword() { return password; }
    /**
     * Устанавливает пароль.
     * @param value пароль
     */
    public void setPassword(String value) { password = value; }
}
