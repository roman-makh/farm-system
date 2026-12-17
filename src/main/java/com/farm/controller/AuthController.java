package com.farm.controller;
import com.farm.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
/**
 * Обрабатывает HTML-регистрацию; роль не привязывается к запросу, вход выполняет Spring Security.
 */
@Controller
public class AuthController {
    /**
     * Доступ к учётным записям.
     */
    private final UserService users;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param users доступ к учётным записям
     */
    public AuthController(UserService users) { this.users = users; }
    /**
     * Разрешает привязку только регистрационных данных.
     * @param binder настройки привязки полей HTTP-запроса
     */
    @InitBinder("registration") void registrationBinder(WebDataBinder binder) { binder.setAllowedFields("fullName", "email", "password"); }
    /**
     * Отображает форму входа.
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/login") String login() { return "login"; }
    /**
     * Проверяет регистрационные данные и создаёт учётную запись USER.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/register") String register(Model model) { model.addAttribute("registration", new RegistrationForm()); return "register"; }
    /**
     * Проверяет регистрационные данные и создаёт учётную запись USER.
     * @param form данные формы
     * @param errors результат привязки и проверки формы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping("/register") String register(@Valid @ModelAttribute("registration") RegistrationForm form, BindingResult errors) {
        if (errors.hasErrors()) return "register";
        try { users.register(form); }
        catch (DuplicateEmailException ex) { errors.rejectValue("email", "duplicate", ex.getMessage()); return "register"; }
        return "redirect:/login?registered";
    }
}
