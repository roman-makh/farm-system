package com.farm.controller;
import com.farm.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/**
 * Отображает безопасные строки пользователей и принимает POST-изменение роли с серверной валидацией.
 */
@Controller @RequestMapping("/users")
public class UserController {
    /**
     * Сервис бизнес-операций.
     */
    private final UserManagementService service;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param service сервис бизнес-операций
     */
    public UserController(UserManagementService service) { this.service = service; }
    /**
     * Ограничивает привязку запроса разрешёнными полями формы.
     * @param binder настройки привязки полей HTTP-запроса
     */
    @InitBinder("roleChange") void binder(WebDataBinder binder) { binder.setAllowedFields("role"); }
    /**
     * Отображает список записей с учётом доступных пользователю действий.
     * @param model модель HTML-страницы
     * @param auth текущая аутентификация
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping String list(Model model, Authentication auth) {
        model.addAttribute("users", service.list());
        model.addAttribute("currentEmail", UserService.normalizeEmail(auth.getName()));
        return "users";
    }
    /**
     * Проверяет форму и изменяет роль другого пользователя.
     * @param id идентификатор записи
     * @param form данные формы
     * @param errors результат привязки и проверки формы
     * @param flash сообщения для следующего запроса после перенаправления
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping("/{id}/role") String role(@PathVariable Long id, @Valid @ModelAttribute("roleChange") RoleChangeForm form, BindingResult errors, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            flash.addFlashAttribute("error", "Выберите допустимую роль: USER или ADMIN");
            return "redirect:/users";
        }
        service.changeRole(id, form.getRole());
        flash.addFlashAttribute("message", "Роль изменена. Она будет применена при следующем входе пользователя.");
        return "redirect:/users";
    }
}
