package com.farm.service;
import com.farm.model.Role;
import jakarta.validation.constraints.NotNull;
/** Разрешает передать только одну из ролей USER/ADMIN; личность инициатора не берётся из формы. */
public class RoleChangeForm {
    @NotNull(message = "Выберите роль USER или ADMIN")
    private Role role;
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
