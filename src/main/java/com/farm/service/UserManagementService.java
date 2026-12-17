package com.farm.service;
import com.farm.model.Role;
import com.farm.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
/**
 * Разрешает ADMIN назначать роли другим пользователям; в представление не передаёт хеши паролей.
 */
@Service @Validated
public class UserManagementService {
    /**
     * Строка списка пользователей без пароля и его хеша.
     * @param id идентификатор записи
     * @param fullName ФИО пользователя
     * @param email электронная почта
     * @param role роль пользователя
     */
    public record UserRow(Long id, String fullName, String email, Role role) {}
    /**
     * Доступ к учётным записям.
     */
    private final UserRepository users;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param users доступ к учётным записям
     */
    public UserManagementService(UserRepository users) { this.users = users; }
    /**
     * Возвращает строки списка для HTML с учётом параметров и прав доступа.
     * @return результат выборки с учётом условий метода
     */
    @PreAuthorize("hasRole('ADMIN')") @Transactional(readOnly = true)
    public List<UserRow> list() {
        return users.findAll(Sort.by("fullName", "id")).stream()
            .map(u -> new UserRow(u.getId(), u.getFullName(), u.getEmail(), u.getRole())).toList();
    }
    /**
     * Назначает роль другому пользователю; собственную запись определяет из SecurityContext и отклоняет её изменение.
     * @param id идентификатор записи
     * @param role роль пользователя
     */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void changeRole(@NotNull Long id, @NotNull(message = "Выберите роль USER или ADMIN") Role role) {
        var currentEmail = UserService.normalizeEmail(SecurityContextHolder.getContext().getAuthentication().getName());
        var target = users.findById(id).orElseThrow(RecordNotFoundException::new);
        if (target.getEmail().equals(currentEmail)) throw new BusinessRuleException("Свою роль изменять нельзя. Администратор не может лишить себя прав.");
        target.setRole(role); users.flush();
    }
}
