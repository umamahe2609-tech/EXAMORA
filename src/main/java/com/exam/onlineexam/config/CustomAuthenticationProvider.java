package com.exam.onlineexam.config;

import com.exam.onlineexam.entity.Admin;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.AdminRepository;
import com.exam.onlineexam.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomAuthenticationProvider(
            UserRepository userRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(
            Authentication authentication)
            throws AuthenticationException {

        String email = authentication.getName();
        String password = authentication.getCredentials().toString();

        // Check admin account first
        Admin admin =
                adminRepository
                        .findByEmail(email)
                        .orElse(null);

        if (admin != null &&
                passwordEncoder.matches(
                        password,
                        admin.getPassword())) {

            return new UsernamePasswordAuthenticationToken(
                    admin.getEmail(),
                    null,
                    Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_ADMIN")
                    )
            );
        }

        // Check student account
        User user =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        if (user != null &&
                passwordEncoder.matches(
                        password,
                        user.getPassword())) {

            return new UsernamePasswordAuthenticationToken(
                    user.getEmail(),
                    null,
                    Collections.singletonList(
                            new SimpleGrantedAuthority("ROLE_STUDENT")
                    )
            );
        }

        throw new BadCredentialsException(
                "Invalid email or password"
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class
                .isAssignableFrom(authentication);
    }
}
