package com.farm.service;
import com.farm.model.Role;
import jakarta.validation.constraints.NotNull;
/**
 * Разрешает передать только одну из ролей USER/ADMIN; личность инициатора не берётся из формы.
 */
public class RoleChangeForm {
    /** Создаёт объект с исходными значениями полей. */
    public RoleChangeForm() {}

    /**
     * Роль пользователя.
     */
    @NotNull(message = "Выберите роль USER или ADMIN")
    private Role role;
    /**
     * Возвращает роль пользователя.
     * @return роль пользователя
     */
    public Role getRole() { return role; }
    /**
     * Устанавливает роль пользователя.
     * @param role роль пользователя
     */
    public void setRole(Role role) { this.role = role; }
}
