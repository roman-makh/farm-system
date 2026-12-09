package com.farm.service;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
/** Проверяет регистрационные данные и ограничение BCrypt в 72 байта UTF-8. */
public class RegistrationForm {
    @NotBlank(message = "Укажите ФИО") @Size(max = 150, message = "ФИО не должно превышать 150 символов")
    private String fullName = "";
    @NotBlank(message = "Укажите электронную почту") @Email(message = "Укажите корректный адрес электронной почты")
    @Size(max = 255, message = "Почта не должна превышать 255 символов")
    private String email = "";
    @NotBlank(message = "Укажите пароль") @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
    private String password = "";
    @AssertTrue(message = "Пароль не должен превышать 72 байта UTF-8")
    public boolean isPasswordWithinBcryptLimit() { return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72; }
    public String getFullName() { return fullName; }
    public void setFullName(String value) { fullName = value == null ? null : value.strip(); }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = UserService.normalizeEmail(value); }
    public String getPassword() { return password; }
    public void setPassword(String value) { password = value; }
}
