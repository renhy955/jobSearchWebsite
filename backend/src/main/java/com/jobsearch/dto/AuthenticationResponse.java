package com.jobsearch.dto;

import com.jobsearch.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationResponse {
    private String token;
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private User.UserRole userRole;
}