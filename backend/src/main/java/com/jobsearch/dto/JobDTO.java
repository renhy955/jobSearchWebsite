package com.jobsearch.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDTO {
    
    private Long id;
    private String title;
    private String description;
    private String requirements;
    private String responsibilities;
    private String location;
    private String jobType;
    private String experienceLevel;
    private String salaryRange;
    private Double minSalary;
    private Double maxSalary;
    private String currency;
    private CompanyDTO company;
    private JobCategoryDTO category;
    private Set<SkillDTO> skills;
    private String status;
    private Boolean isFeatured;
    private Boolean isUrgent;
    private LocalDateTime applicationDeadline;
    private Integer vacancies;
    private Integer viewsCount;
    private Integer applicationsCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
