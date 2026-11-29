package com.example.cryptoexchange.config;

import com.example.cryptoexchange.model.AdminUser;
import com.example.cryptoexchange.model.CustomerUser;
import com.example.cryptoexchange.model.ManagerUser;
import com.example.cryptoexchange.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            logger.info("Пользователи уже существуют — инициализация пропущена");
            return;
        }

        logger.info("Инициализация начальных пользователей...");

        AdminUser admin = new AdminUser("admin", "admin@crypto.com",
                passwordEncoder.encode("admin123"));
        userRepository.save(admin);

        ManagerUser manager = new ManagerUser("manager", "manager@crypto.com",
                passwordEncoder.encode("manager123"), "Trading");
        userRepository.save(manager);

        CustomerUser customer = new CustomerUser("customer", "customer@crypto.com",
                passwordEncoder.encode("customer123"), 10000.0);
        userRepository.save(customer);

        logger.info("Создано 3 пользователя: admin, manager, customer");
    }
}