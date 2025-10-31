package com.estuate.zuoraapp.service;

import com.estuate.zuoraapp.dto.*;
import com.estuate.zuoraapp.exception.AppException;
import com.estuate.zuoraapp.model.User;
import com.estuate.zuoraapp.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service @RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public UserDto signup(SignupRequest req) {
        return userService.createUser(req);
    }

    public AuthResponse login(AuthRequest req) {
        User u = userService.findByEmailOrThrow(req.getEmail());
        if (!encoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new AppException("Invalid credentials", HttpStatus.UNAUTHORIZED);
        }
        String token = jwt.generateToken(
                u.getEmail(),
                Map.of("userId", u.getId(), "name", u.getName(), "role", u.getRole())
        );
        return AuthResponse.builder()
                .user(UserService.toDto(u))
                .token(token)
                .build();
    }
}
