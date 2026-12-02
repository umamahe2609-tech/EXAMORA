package com.exam.onlineexam.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public AuthController(
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository) {

        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/login")
    public String login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        // Authenticate the user
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        // Create a new SecurityContext
        SecurityContext securityContext =
                SecurityContextHolder.createEmptyContext();

        securityContext.setAuthentication(authentication);

        SecurityContextHolder.setContext(securityContext);

        // Explicitly create an HTTP session
        httpRequest.getSession(true);

        // Save the authenticated SecurityContext into the session
        securityContextRepository.saveContext(
                securityContext,
                httpRequest,
                httpResponse
        );

        return "Login successful";
    }

    @PostMapping("/logout")
    public String logout(
            HttpServletRequest httpRequest) {

        SecurityContextHolder.clearContext();

        // Invalidate the current session
        if (httpRequest.getSession(false) != null) {
            httpRequest.getSession(false).invalidate();
        }

        return "Logout successful";
    }

    @GetMapping("/me")
    public String currentUser(
            Authentication authentication) {

        if (authentication == null) {
            return "Not logged in";
        }

        return authentication.getName()
                + " - "
                + authentication.getAuthorities();
    }

    public static class LoginRequest {

        private String email;
        private String password;

        public LoginRequest() {
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}