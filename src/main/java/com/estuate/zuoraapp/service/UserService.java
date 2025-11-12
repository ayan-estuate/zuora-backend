package com.estuate.zuoraapp.service;

import com.estuate.zuoraapp.dto.SignupRequest;
import com.estuate.zuoraapp.dto.UserDto;
import com.estuate.zuoraapp.exception.AppException;
import com.estuate.zuoraapp.model.User;
import com.estuate.zuoraapp.repository.UserRepository;
import com.estuate.zuoraapp.util.SecurityConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserDto createUser(SignupRequest req) {
        if (users.existsByEmail(req.getEmail())) {
            throw new AppException("Email already registered", HttpStatus.CONFLICT);
        }
        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .passwordHash(encoder.encode(req.getPassword()))
                .role(SecurityConstants.ROLE_USER)
                .zuoraApproverId(req.getZuoraApproverId())
                .build();
        user = users.save(user);
        log.info("{}", user);
        return toDto(user);
    }

    public User findByEmailOrThrow(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.UNAUTHORIZED));
    }

    public static UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .role(u.getRole())
                .zuoraApproverId(u.getZuoraApproverId())
                .build();
    }
}
