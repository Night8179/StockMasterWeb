package ru.overflow.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.overflow.dto.LoginDto;
import ru.overflow.dto.RegistrationDto;
import ru.overflow.entity.User;
import ru.overflow.service.UserService;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registrationDto", new RegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registrationDto") RegistrationDto dto,
                               BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) return "register";
        try {
            userService.registerUser(dto);
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }
        return "redirect:/login?success";
    }

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(required = false) String success,
                                @RequestParam(required = false) String error,
                                @RequestParam(required = false) String logout,
                                Model model) {
        model.addAttribute("loginDto", new LoginDto());
        if (success != null) model.addAttribute("successMessage", "Регистрация успешна! Войдите.");
        if (error != null) model.addAttribute("errorMessage", error);
        if (logout != null) model.addAttribute("successMessage", "Вы вышли из системы.");
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@Valid @ModelAttribute("loginDto") LoginDto dto,
                            BindingResult bindingResult,
                            HttpSession session,
                            Model model) {
        if (bindingResult.hasErrors()) return "login";

        try {
            User user = userService.login(dto.getUsername(), dto.getPassword());
            session.setAttribute("currentUser", user);

            // НОВОЕ: если админ — сразу в админ-панель
            if (user.isAdmin()) {
                return "redirect:/admin/dashboard";
            }
            return "redirect:/profile";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }
}