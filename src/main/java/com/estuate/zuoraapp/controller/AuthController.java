package com.estuate.zuoraapp.controller;

import com.estuate.zuoraapp.dto.*;
import com.estuate.zuoraapp.service.AuthService;
import com.estuate.zuoraapp.util.ApiPaths;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping(ApiPaths.AUTH_BASE)
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserDto>> signup(@Valid @RequestBody SignupRequest req) {
        UserDto user = auth.signup(req);

        ApiResponse<UserDto> response = ApiResponse.<UserDto>builder()
                .success(true)
                .message("Account created successfully")
                .statusCode(HttpStatus.CREATED.value())
                .data(user)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest req) {
        AuthResponse resp = auth.login(req);

        ApiResponse<AuthResponse> response = ApiResponse.<AuthResponse>builder()
                .success(true)
                .message("Login successful")
                .statusCode(HttpStatus.OK.value())
                .data(resp)
                .build();

        return ResponseEntity.ok(response);
    }
}
