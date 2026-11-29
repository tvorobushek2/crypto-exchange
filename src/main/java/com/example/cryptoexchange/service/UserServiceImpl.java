package com.example.cryptoexchange.service;

import com.example.cryptoexchange.exception.UserAlreadyExistsException;
import com.example.cryptoexchange.exception.UserNotFoundException;
import com.example.cryptoexchange.model.User;
import com.example.cryptoexchange.model.UserRole;
import com.example.cryptoexchange.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User addUser(User user) {
        logger.info("Создание нового пользователя: email={}, role={}", user.getEmail(), user.getRole());

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            logger.warn("Попытка создать дубликат пользователя с email={}", user.getEmail());
            throw new UserAlreadyExistsException(user.getEmail());
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saved = userRepository.save(user);

        logger.info("Пользователь успешно создан с ID={}", saved.getId());
        return saved;
    }

    @Override
    public User updateUser(Long id, User user) {
        logger.info("Обновление пользователя с ID={}", id);
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        existing.setUsername(user.getUsername());
        existing.setEmail(user.getEmail());
        return userRepository.save(existing);
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public List<User> getAllUsers() {
        logger.debug("Получение списка всех пользователей");
        return userRepository.findAll();
    }

    @Override
    public List<User> findUsersByRole(UserRole role) {
        logger.debug("Поиск пользователей с ролью {}", role);
        return userRepository.findByRole(role);
    }

    @Override
    public boolean deleteUser(Long id) {
        logger.info("Удаление пользователя с ID={}", id);
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            logger.info("Пользователь с ID={} удалён", id);
            return true;
        }
        throw new UserNotFoundException(id);
    }

    @Override
    public void displayUsers() {
        userRepository.findAll().forEach(System.out::println);
    }
}