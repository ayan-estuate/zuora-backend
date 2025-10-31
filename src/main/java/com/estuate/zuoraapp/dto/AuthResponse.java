package com.estuate.zuoraapp.dto;

import lombok.*;

@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class AuthResponse {
    private UserDto user;
    private String token;
}
