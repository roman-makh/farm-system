package com.farm.config;
import com.farm.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
/**
 * Однократно создаёт администратора из окружения; существующие пароль и роль не изменяет.
 */
@Component
public class AdminInitializer implements CommandLineRunner {
    /**
     * Доступ к учётным записям.
     */
    private final UserService users;
    /**
     * Электронная почта.
     */
    private final String email, password, fullName;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param users доступ к учётным записям
     * @param email электронная почта
     * @param password пароль
     * @param fullName ФИО пользователя
     */
    public AdminInitializer(UserService users, @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password, @Value("${app.admin.full-name}") String fullName) {
        this.users = users; this.email = email; this.password = password; this.fullName = fullName;
    }
    /**
     * Создаёт первоначального администратора, если его почта ещё не зарегистрирована.
     * @param args аргументы командной строки
     */
    @Override public void run(String... args) {
        RegistrationForm form = new RegistrationForm();
        form.setEmail(email); form.setPassword(password); form.setFullName(fullName);
        users.ensureAdmin(form);
    }
}
