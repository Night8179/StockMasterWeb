package ru.overflow.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.overflow.dto.ProfileDto;
import ru.overflow.entity.User;
import ru.overflow.service.UserService;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    // Вспомогательный метод проверки: есть ли юзер в сессии?
    private User getAuthenticatedUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }

    @GetMapping
    public String showProfile(HttpSession session, Model model) {
        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login?error=Сначала войдите в систему";
        }

        // Готовим DTO с текущими данными для формы
        ProfileDto profileDto = new ProfileDto();
        profileDto.setFullName(user.getFullName());
        profileDto.setCompany(user.getCompany());

        model.addAttribute("profileDto", profileDto);
        model.addAttribute("user", user); // Чтобы вывести имя в шапке
        return "profile";
    }

    @PostMapping
    public String updateProfile(@Valid @ModelAttribute("profileDto") ProfileDto dto,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model) {

        User user = getAuthenticatedUser(session);
        if (user == null) {
            return "redirect:/login?error=Сначала войдите в систему";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            return "profile";
        }

        try {
            userService.updateProfile(user.getId(), dto);

            // Обновляем объект в сессии, чтобы видеть свежие данные сразу
            User updatedUser = userService.getUserById(user.getId());
            session.setAttribute("currentUser", updatedUser);

            model.addAttribute("successMessage", "Данные успешно сохранены!");
            model.addAttribute("user", updatedUser);

            // Очищаем поля пароля в форме после успеха
            ProfileDto clearedDto = new ProfileDto();
            clearedDto.setFullName(updatedUser.getFullName());
            clearedDto.setCompany(updatedUser.getCompany());
            model.addAttribute("profileDto", clearedDto);

        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("user", user);
        }

        return "profile";
    }
}