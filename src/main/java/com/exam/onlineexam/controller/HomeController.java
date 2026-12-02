package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public HomeController(
            UserService userService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    // ==========================================
    // 1. HOME PAGE
    // ==========================================
    @GetMapping("/")
    public String home(Model model, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("isAdmin", isAdmin);
            model.addAttribute("userEmail", authentication.getName());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "index";
    }

    // ==========================================
    // 2. STUDENT REGISTRATION
    // ==========================================
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerStudent(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        if (name.trim().isEmpty() || email.trim().isEmpty() || password.trim().isEmpty()) {
            model.addAttribute("error", "All fields are required.");
            return "register";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "register";
        }

        if (userService.existsByEmail(email.trim())) {
            model.addAttribute("error", "An account with this email already exists.");
            return "register";
        }

        User newUser = new User(name.trim(), email.trim(), password, "STUDENT");
        userService.registerUser(newUser);

        return "redirect:/login?registered=true";
    }

    // ==========================================
    // 3. STUDENT LOGIN
    // ==========================================
    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(value = "registered", required = false) String registered,
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (registered != null) {
            model.addAttribute("success", "Registration successful! Please login.");
        }
        if (error != null) {
            model.addAttribute("error", "Invalid email or password.");
        }
        if (logout != null) {
            model.addAttribute("info", "You have been logged out successfully.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String processStudentLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email.trim(), password)
            );

            // Verify role is STUDENT
            boolean isStudent = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

            if (!isStudent) {
                model.addAttribute("error", "This portal is for students only. Please use the Admin Login.");
                return "login";
            }

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);

            request.getSession(true);
            securityContextRepository.saveContext(securityContext, request, response);

            return "redirect:/dashboard";

        } catch (AuthenticationException e) {
            model.addAttribute("error", "Invalid email or password.");
            return "login";
        }
    }

    // ==========================================
    // 5. ADMIN LOGIN
    // ==========================================
    @GetMapping("/admin/login")
    public String showAdminLoginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("error", "Invalid admin email or password.");
        }
        if (logout != null) {
            model.addAttribute("info", "You have been logged out successfully.");
        }
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String processAdminLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email.trim(), password)
            );

            // Verify role is ADMIN
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                model.addAttribute("error", "Access denied: Admin credentials required.");
                return "admin-login";
            }

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(authentication);
            SecurityContextHolder.setContext(securityContext);

            request.getSession(true);
            securityContextRepository.saveContext(securityContext, request, response);

            return "redirect:/admin/dashboard";

        } catch (AuthenticationException e) {
            model.addAttribute("error", "Invalid admin credentials.");
            return "admin-login";
        }
    }

    // ==========================================
    // LOGOUT
    // ==========================================
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/?logout=true";
    }
}
