package com.farm.service;
import com.farm.model.*;
import com.farm.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
/**
 * Регистрирует только USER, хеширует пароль и сохраняет существующую роль при инициализации ADMIN.
 */
@Service @Validated
public class UserService {
    /**
     * Доступ к учётным записям.
     */
    private final UserRepository users;
    /**
     * Кодировщик паролей BCrypt.
     */
    private final PasswordEncoder encoder;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param users доступ к учётным записям
     * @param encoder кодировщик паролей BCrypt
     */
    public UserService(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }
    /**
     * Удаляет крайние пробелы и приводит почту к нижнему регистру.
     * @param email электронная почта
     * @return результат выборки с учётом условий метода
     */
    public static String normalizeEmail(String email) { return email == null ? null : email.strip().toLowerCase(Locale.ROOT); }
    /**
     * Создаёт USER с хешем BCrypt; повторная нормализованная почта отклоняется.
     * @param form данные формы
     */
    public void register(@Valid RegistrationForm form) { create(form, Role.USER); }
    /**
     * Создаёт ADMIN при отсутствии почты; существующие реквизиты и роль сохраняет.
     * @param form данные формы
     */
    public void ensureAdmin(@Valid RegistrationForm form) {
        var existing = users.findByEmail(form.getEmail());
        // An existing account may have been legitimately demoted by another administrator.
        if (existing.isPresent()) return;
        try { create(form, Role.ADMIN); }
        catch (DuplicateEmailException ex) {
            if (users.findByEmail(form.getEmail()).isEmpty()) throw ex;
        }
    }
    /**
     * Сохраняет учётную запись с заданной ролью и хешем BCrypt; отклоняет повторную почту.
     * @param form данные формы
     * @param role роль пользователя
     */
    private void create(RegistrationForm form, Role role) {
        if (users.existsByEmail(form.getEmail())) throw new DuplicateEmailException();
        try { users.saveAndFlush(new User(form.getFullName(), form.getEmail(), encoder.encode(form.getPassword()), role)); }
        catch (DataIntegrityViolationException ex) {
            if (users.existsByEmail(form.getEmail())) throw new DuplicateEmailException();
            throw ex;
        }
    }
}
