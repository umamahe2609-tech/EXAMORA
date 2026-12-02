package com.exam.onlineexam.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            CustomAuthenticationProvider authenticationProvider) {

        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {

        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CustomAuthenticationProvider authenticationProvider,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .securityContext(securityContext -> securityContext
                .securityContextRepository(
                    securityContextRepository
                )
            )

            .authenticationProvider(authenticationProvider)

            .authorizeHttpRequests(auth -> auth
                // Public pages and static assets
                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/admin/login",
                    "/logout",
                    "/login.html",
                    "/admin-login.html",
                    "/register.html",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()

                // Public auth APIs
                .requestMatchers(
                    "/api/auth/**",
                    "/api/users/register",
                    "/api/users/login"
                ).permitAll()

                // Admin pages and APIs
                .requestMatchers(
                    "/admin/**",
                    "/api/admins/**",
                    "/admin-*.html"
                ).hasRole("ADMIN")

                // Student pages and submit API
                .requestMatchers(
                    "/dashboard",
                    "/exams",
                    "/exam/**",
                    "/result/**",
                    "/profile",
                    "/dashboard.html",
                    "/exam.html",
                    "/result.html",
                    "/api/results/submit"
                ).hasRole("STUDENT")

                // Other APIs
                .requestMatchers(
                    "/api/results/**",
                    "/api/exams/**",
                    "/api/questions/**",
                    "/api/users"
                ).authenticated()

                .requestMatchers("/**/*.html").permitAll()
                .anyRequest().permitAll()
            );

        return http.build();
    }
}