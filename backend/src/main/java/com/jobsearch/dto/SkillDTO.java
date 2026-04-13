package com.jobsearch.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDTO {
    
    private Long id;
    private String name;
    private String category;
}
