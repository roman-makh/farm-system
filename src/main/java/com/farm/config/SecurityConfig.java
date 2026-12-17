package com.farm.config;
import com.farm.repository.UserRepository;
import com.farm.service.UserService;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
/**
 * Настраивает сессионный вход, BCrypt, CSRF и серверные ограничения USER/ADMIN для HTML-маршрутов.
 */
@Configuration
@org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
public class SecurityConfig {
    /** Создаёт объект с исходными значениями полей. */
    public SecurityConfig() {}

    /**
     * Создаёт кодировщик паролей BCrypt.
     * @return результат выборки с учётом условий метода
     */
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    /**
     * Загружает данные аутентификации по нормализованной почте.
     * @param users доступ к учётным записям
     * @return результат выборки с учётом условий метода
     */
    @Bean UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(UserService.normalizeEmail(email))
            .map(u -> User.withUsername(u.getEmail()).password(u.getPasswordHash()).roles(u.getRole().name()).build())
            .orElseThrow(() -> new UsernameNotFoundException("Неверная почта или пароль"));
    }
    /**
     * Настраивает сессионный вход, выход и ограничения HTTP-доступа.
     * @throws Exception если не удалось построить цепочку фильтров безопасности
     * @param http настройки безопасности HTTP-запросов
     * @return результат выборки с учётом условий метода
     */
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/login", "/register", "/css/**", "/error").permitAll()
            .requestMatchers("/users", "/users/**").hasRole("ADMIN")
            .requestMatchers(org.springframework.http.HttpMethod.POST, "/land-plots", "/land-plots/**", "/crops", "/crops/**", "/plantings", "/plantings/**", "/harvests", "/harvests/**").hasRole("ADMIN")
            .requestMatchers("/land-plots/new", "/land-plots/*/edit", "/crops/new", "/crops/*/edit", "/plantings/new", "/plantings/*/edit", "/harvests/new", "/harvests/*/edit").hasRole("ADMIN")
            .anyRequest().hasAnyRole("USER", "ADMIN"))
            .formLogin(form -> form.loginPage("/login").usernameParameter("email").defaultSuccessUrl("/land-plots", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .exceptionHandling(errors -> errors.accessDeniedPage("/access-denied"))
            .build();
    }
}
