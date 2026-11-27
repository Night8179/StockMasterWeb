package ru.overflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegistrationDto {

    @NotBlank(message = "ФИО обязательно")
    private String fullName;

    @NotBlank(message = "Название организации обязательно")
    private String company;


    @NotBlank(message = "Логин обязателен")
    @Size(min = 3, message = "Логин должен содержать минимум 3 символа")
    private String username;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 8, message = "Пароль должен содержать минимум 8 символов")
    private String password;

    @NotBlank(message = "Подтверждение пароля обязательно")
    private String confirmPassword;
}