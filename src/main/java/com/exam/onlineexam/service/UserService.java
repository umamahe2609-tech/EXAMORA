package com.exam.onlineexam.service;

import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {

        // Store new passwords securely using BCrypt
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    public User loginUser(User user) {

        User existingUser =
                userRepository
                        .findByEmail(user.getEmail())
                        .orElse(null);

        if (existingUser == null) {
            return null;
        }

        String enteredPassword = user.getPassword();
        String storedPassword = existingUser.getPassword();

        // Check a BCrypt password
        if (passwordEncoder.matches(
                enteredPassword,
                storedPassword)) {

            return existingUser;
        }

        // Migrate an old plain-text password to BCrypt
        if (storedPassword.equals(enteredPassword)) {

            existingUser.setPassword(
                    passwordEncoder.encode(enteredPassword)
            );

            userRepository.save(existingUser);

            return existingUser;
        }

        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public boolean existsByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    public long countUsers() {
        return userRepository.count();
    }
}