package ru.overflow.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.overflow.dto.ProfileDto;
import ru.overflow.dto.RegistrationDto;
import ru.overflow.entity.User;
import ru.overflow.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public void registerUser(RegistrationDto dto) throws Exception {
        // 1. Проверка совпадения паролей
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new Exception("Пароли не совпадают");
        }

        // 2. Проверка на существующий логин
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new Exception("Пользователь с таким логином уже существует");
        }

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setCompany(dto.getCompany());
        user.setUsername(dto.getUsername());
        // Сохраняем пароль как есть (без хеширования)
        user.setPassword(dto.getPassword());

        userRepository.save(user);
    }

    // Метод для авторизации (простое сравнение строк)
    public User login(String username, String rawPassword) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new Exception("Неверный логин или пароль"));

        // Сравниваем строки напрямую
        if (!user.getPassword().equals(rawPassword)) {
            throw new Exception("Неверный логин или пароль");
        }
        return user;
    }

    // Метод для обновления профиля
    public void updateProfile(Long userId, ProfileDto dto) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("Пользователь не найден"));

        user.setFullName(dto.getFullName());
        user.setCompany(dto.getCompany());

        // Если пользователь решил сменить пароль
        if (dto.getNewPassword() != null && !dto.getNewPassword().isEmpty()) {
            if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
                throw new Exception("Новые пароли не совпадают");
            }
            if (dto.getNewPassword().length() < 8) {
                throw new Exception("Новый пароль должен содержать минимум 8 символов");
            }
            // Сохраняем новый пароль как есть
            user.setPassword(dto.getNewPassword());
        }

        userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
}