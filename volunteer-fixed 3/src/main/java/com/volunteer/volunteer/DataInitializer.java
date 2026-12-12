package com.volunteer.volunteer;

import com.volunteer.volunteer.entity.User;
import com.volunteer.volunteer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates the default administrator on first start. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createAdmin(UserRepository users, PasswordEncoder encoder,
                                  @Value("${app.admin.name}") String name,
                                  @Value("${app.admin.email}") String email,
                                  @Value("${app.admin.password}") String password) {
        return args -> {
            if (!users.existsByRole(User.ADMIN)) {
                User admin = new User();
                admin.setName(name);
                admin.setEmail(email.toLowerCase());
                admin.setPhone("");
                admin.setSkills("");
                admin.setPassword(encoder.encode(password));
                admin.setRole(User.ADMIN);
                admin.setStatus(User.APPROVED);
                users.save(admin);
                System.out.println("Default administrator created: " + admin.getEmail());
            }
        };
    }
}
