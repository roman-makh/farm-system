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
/** Отображает безопасные строки пользователей и принимает POST-изменение роли с серверной валидацией. */
@Controller @RequestMapping("/users")
public class UserController {
    private final UserManagementService service;
    public UserController(UserManagementService service) { this.service = service; }
    @InitBinder("roleChange") void binder(WebDataBinder binder) { binder.setAllowedFields("role"); }
    @GetMapping String list(Model model, Authentication auth) {
        model.addAttribute("users", service.list());
        model.addAttribute("currentEmail", UserService.normalizeEmail(auth.getName()));
        return "users";
    }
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
