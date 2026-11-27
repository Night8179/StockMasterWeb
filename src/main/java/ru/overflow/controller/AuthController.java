package ru.overflow.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.overflow.dto.RegistrationDto;
import ru.overflow.service.UserService;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Отдаём страницу регистрации (GET)
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registrationDto", new RegistrationDto());
        return "register"; // Имя файла register.html в папке templates
    }

    // Принимаем данные формы (POST)
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registrationDto") RegistrationDto dto,
            BindingResult bindingResult,
            Model model
    ) {
        // 1. Проверка валидации аннотаций (@NotBlank, @Size)
        if (bindingResult.hasErrors()) {
            return "register"; // Возвращаем форму с ошибками
        }

        try {
            userService.registerUser(dto);
        } catch (Exception e) {
            // Ловим бизнес-ошибки (пароли не совпадают, логин занят)
            model.addAttribute("errorMessage", e.getMessage());
            return "register";
        }

        // Успех! Редирект на страницу входа (или куда нужно)
        return "redirect:/login?success";
    }
}