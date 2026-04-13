package com.jobsearch.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String firstName;
    private String lastName;
    private String avatar;
    private String bio;
    private String role;
    private String status;
    private Set<SkillDTO> skills;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}
