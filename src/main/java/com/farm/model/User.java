package com.farm.model;
import jakarta.persistence.*;
/**
 * Учётная запись с нормализованной почтой и хешем BCrypt; открытый пароль в сущности не хранится.
 */
@Entity
@Table(name = "users")
public class User {
    /**
     * Идентификатор записи.
     */
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * ФИО пользователя.
     */
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;
    /**
     * Электронная почта.
     */
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    /**
     * Хеш пароля BCrypt.
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    /**
     * Роль пользователя.
     */
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Role role;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     */
    protected User() {}
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param fullName ФИО пользователя
     * @param email электронная почта
     * @param passwordHash хеш пароля BCrypt
     * @param role роль пользователя
     */
    public User(String fullName, String email, String passwordHash, Role role) {
        this.fullName = fullName; this.email = email; this.passwordHash = passwordHash; this.role = role;
    }
    /**
     * Возвращает идентификатор записи.
     * @return идентификатор записи
     */
    public Long getId() { return id; }
    /**
     * Возвращает ФИО пользователя.
     * @return ФИО пользователя
     */
    public String getFullName() { return fullName; }
    /**
     * Возвращает электронная почта.
     * @return электронная почта
     */
    public String getEmail() { return email; }
    /**
     * Возвращает хеш пароля BCrypt.
     * @return хеш пароля BCrypt
     */
    public String getPasswordHash() { return passwordHash; }
    /**
     * Устанавливает роль пользователя.
     * @param role роль пользователя
     */
    public void setRole(Role role) { this.role = java.util.Objects.requireNonNull(role); }
    /**
     * Возвращает роль пользователя.
     * @return роль пользователя
     */
    public Role getRole() { return role; }
}
