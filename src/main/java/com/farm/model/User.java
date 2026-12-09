package com.farm.model;
import jakarta.persistence.*;
/** Учётная запись с нормализованной почтой и хешем BCrypt; открытый пароль в сущности не хранится. */
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private Role role;
    protected User() {}
    public User(String fullName, String email, String passwordHash, Role role) {
        this.fullName = fullName; this.email = email; this.passwordHash = passwordHash; this.role = role;
    }
    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public void setRole(Role role) { this.role = java.util.Objects.requireNonNull(role); }
    public Role getRole() { return role; }
}
