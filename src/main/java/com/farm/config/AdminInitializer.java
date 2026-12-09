package com.farm.config;
import com.farm.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
/** Однократно создаёт администратора из окружения; существующие пароль и роль не изменяет. */
@Component
public class AdminInitializer implements CommandLineRunner {
    private final UserService users;
    private final String email, password, fullName;
    public AdminInitializer(UserService users, @Value("${app.admin.email}") String email,
            @Value("${app.admin.password}") String password, @Value("${app.admin.full-name}") String fullName) {
        this.users = users; this.email = email; this.password = password; this.fullName = fullName;
    }
    @Override public void run(String... args) {
        RegistrationForm form = new RegistrationForm();
        form.setEmail(email); form.setPassword(password); form.setFullName(fullName);
        users.ensureAdmin(form);
    }
}
