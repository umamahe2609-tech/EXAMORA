package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Admin;
import com.exam.onlineexam.service.AdminDetails;
import com.exam.onlineexam.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admins")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Register a new admin
    @PostMapping("/register")
    public Admin registerAdmin(@RequestBody Admin admin) {
        return adminService.registerAdmin(admin);
    }

    // Old admin login endpoint
    @PostMapping("/login")
    public Admin loginAdmin(@RequestBody Admin admin) {
        return adminService.loginAdmin(admin);
    }

    // Get admin details without exposing passwords
    @GetMapping
    public List<AdminDetails> getAllAdmins() {

        return adminService
                .getAllAdmins()
                .stream()
                .map(admin ->
                        new AdminDetails(
                                admin.getId(),
                                admin.getName(),
                                admin.getEmail()
                        )
                )
                .collect(Collectors.toList());
    }
}