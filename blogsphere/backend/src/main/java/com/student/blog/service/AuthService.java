package com.student.blog.service;

import com.student.blog.model.AppUser;
import com.student.blog.model.AuthToken;
import com.student.blog.repo.AppUserRepository;
import com.student.blog.repo.AuthTokenRepository;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final AppUserRepository userRepository;
    private final AuthTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AppUserRepository userRepository, AuthTokenRepository tokenRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthToken register(String name, String email, String password) {
        userRepository.findByEmail(email).ifPresent(u -> { throw new RuntimeException("Email already exists"); });
        AppUser user = new AppUser();
        user.setName(name);
        user.setEmail(email.toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(password));
        user = userRepository.save(user);
        AuthToken token = new AuthToken();
        token.setUser(user);
        return tokenRepository.save(token);
    }

    public AuthToken login(String email, String password) {
        AppUser user = userRepository.findByEmail(email.toLowerCase()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }
        AuthToken token = new AuthToken();
        token.setUser(user);
        return tokenRepository.save(token);
    }

    public Optional<AppUser> findUserByToken(String token) {
        return tokenRepository.findByTokenValue(token).map(AuthToken::getUser);
    }
}
