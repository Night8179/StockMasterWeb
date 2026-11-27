package ru.overflow.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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

        // 3. Создание и сохранение пользователя
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setCompany(dto.getCompany());
        user.setUsername(dto.getUsername());
        // В реальном проекте здесь нужно хешировать пароль (Spring Security BCrypt)
        user.setPassword(dto.getPassword());

        userRepository.save(user);
    }
}