package com.hackathon.config;

import com.hackathon.Repository.UserRepository;
import com.hackathon.entities.Role;
import com.hackathon.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * En Spring Boot on utiliserait un CommandLineRunner ; en Spring Core MVC
 * on ecoute simplement le ContextRefreshedEvent pour initialiser des donnees
 * de demarrage (ici : un compte admin par defaut pour pouvoir tester l'API).
 *
 * Identifiants par defaut : admin / Admin@123 (a changer immediatement en production).
 */
@Component
public class DataInitializer implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@hackathon.local");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ROLE_ADMIN);
            userRepository.save(admin);
        }
    }
}
