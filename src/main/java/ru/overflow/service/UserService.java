package ru.overflow.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.overflow.dto.ProfileDto;
import ru.overflow.dto.RegistrationDto;
import ru.overflow.entity.User;
import ru.overflow.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public void registerUser(RegistrationDto dto) throws Exception {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new Exception("Пароли не совпадают");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new Exception("Пользователь с таким логином уже существует");
        }

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setCompany(dto.getCompany());
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setAdmin(false); // НОВОЕ: по умолчанию — не админ
        userRepository.save(user);
    }

    public User login(String username, String rawPassword) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new Exception("Неверный логин или пароль"));
        if (!user.getPassword().equals(rawPassword)) {
            throw new Exception("Неверный логин или пароль");
        }
        return user;
    }

    @Transactional
    public void updateProfile(Long userId, ProfileDto dto) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new Exception("Пользователь не найден"));

        user.setFullName(dto.getFullName());
        user.setCompany(dto.getCompany());

        if (dto.getNewPassword() != null && !dto.getNewPassword().isEmpty()) {
            if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
                throw new Exception("Новые пароли не совпадают");
            }
            if (dto.getNewPassword().length() < 8) {
                throw new Exception("Новый пароль должен содержать минимум 8 символов");
            }
            user.setPassword(dto.getNewPassword());
        }
        userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // --- НОВОЕ: методы для админки ---

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}