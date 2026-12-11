package ru.overflow;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.overflow.entity.User;
import ru.overflow.repository.UserRepository;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    // Этот код выполнится один раз при запуске приложения
    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepository) {
        return args -> {
            // Если админа с таким логином нет — создаем
            if (userRepository.findByUsername("superadmin").isEmpty()) {
                User admin = new User();
                admin.setFullName("Главный Администратор");
                admin.setCompany("StockMaster Corp");
                admin.setUsername("superadmin");
                admin.setPassword("admin123"); // Пароль
                admin.setAdmin(true);          // Делаем его админом
                userRepository.save(admin);
                System.out.println("Админ superadmin создан с паролем admin123");
            }
        };
    }
}