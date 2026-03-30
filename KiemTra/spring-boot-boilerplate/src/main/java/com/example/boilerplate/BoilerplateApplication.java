package com.example.boilerplate;

import com.example.boilerplate.entity.User;
import com.example.boilerplate.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class BoilerplateApplication {
    public static void main(String[] args) {
        SpringApplication.run(BoilerplateApplication.class, args);
    }

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            User admin = userRepository.findByUsername("admin").orElseGet(User::new);
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            if (admin.getEmail() == null) {
                admin.setEmail("admin@example.com");
            }
            admin.setRole("ADMIN");
            admin.setProvider("LOCAL");
            userRepository.save(admin);
            System.out.println("Tạo/Cập nhật tài khoản admin thành công: admin / admin");
        };
    }
}
