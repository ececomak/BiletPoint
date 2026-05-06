package com.ece.eventticket.config;

import com.ece.eventticket.entity.Role;
import com.ece.eventticket.entity.User;
import com.ece.eventticket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("1234"))
                    .role(Role.ADMIN)
                    .build());
        }

        if (userRepository.findByUsername("ece").isEmpty()) {
            userRepository.save(User.builder()
                    .username("ece")
                    .password(passwordEncoder.encode("1234"))
                    .role(Role.USER)
                    .build());
        }
    }
}