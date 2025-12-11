package com.yidong.manager.config;

import com.yidong.manager.entity.User;
import com.yidong.manager.model.Role;
import com.yidong.manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        userRepository.findByUsername("admin").orElseGet(() -> {
            User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .fullName("系统管理员")
                .phone("13800000000")
                .role(Role.ADMIN)
                .enabled(true)
                .build();
            return userRepository.save(Objects.requireNonNull(admin));
        });
    }
}
