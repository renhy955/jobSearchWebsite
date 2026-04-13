package com.jobsearch.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    
    private String token;
    private String tokenType;
    private Long expiresIn;
    private UserDTO user;
    
    public static AuthResponse of(String token, Long expiresIn, UserDTO user) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .user(user)
                .build();
    }
}
