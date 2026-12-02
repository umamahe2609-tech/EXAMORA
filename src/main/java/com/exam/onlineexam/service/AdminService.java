package com.exam.onlineexam.service;

import com.exam.onlineexam.entity.Admin;
import com.exam.onlineexam.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Admin registerAdmin(Admin admin) {

        // Store new admin passwords securely using BCrypt
        admin.setPassword(
                passwordEncoder.encode(admin.getPassword())
        );

        return adminRepository.save(admin);
    }

    public Admin loginAdmin(Admin admin) {

        Admin existingAdmin =
                adminRepository
                        .findByEmail(admin.getEmail())
                        .orElse(null);

        if (existingAdmin == null) {
            return null;
        }

        String enteredPassword = admin.getPassword();
        String storedPassword = existingAdmin.getPassword();

        // Check a BCrypt password
        if (passwordEncoder.matches(
                enteredPassword,
                storedPassword)) {

            return existingAdmin;
        }

        // Migrate an old plain-text password to BCrypt
        if (storedPassword.equals(enteredPassword)) {

            existingAdmin.setPassword(
                    passwordEncoder.encode(enteredPassword)
            );

            adminRepository.save(existingAdmin);

            return existingAdmin;
        }

        return null;
    }

    // Get all admins
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    public Optional<Admin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

    public long countAdmins() {
        return adminRepository.count();
    }
}