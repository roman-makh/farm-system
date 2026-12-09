package com.farm.controller;
import com.farm.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
/** Обрабатывает HTML-регистрацию; роль не привязывается к запросу, вход выполняет Spring Security. */
@Controller
public class AuthController {
    private final UserService users;
    public AuthController(UserService users) { this.users = users; }
    @InitBinder("registration") void registrationBinder(WebDataBinder binder) { binder.setAllowedFields("fullName", "email", "password"); }
    @GetMapping("/login") String login() { return "login"; }
    @GetMapping("/register") String register(Model model) { model.addAttribute("registration", new RegistrationForm()); return "register"; }
    @PostMapping("/register") String register(@Valid @ModelAttribute("registration") RegistrationForm form, BindingResult errors) {
        if (errors.hasErrors()) return "register";
        try { users.register(form); }
        catch (DuplicateEmailException ex) { errors.rejectValue("email", "duplicate", ex.getMessage()); return "register"; }
        return "redirect:/login?registered";
    }
}
