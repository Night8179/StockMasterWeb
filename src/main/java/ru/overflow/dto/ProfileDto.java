package ru.overflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProfileDto {
    @NotBlank(message = "ФИО обязательно")
    private String fullName;

    @NotBlank(message = "Название организации обязательно")
    private String company;

    // Поля для смены пароля (не обязательные)
    private String newPassword;
    private String confirmNewPassword;
}