package com.jobsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCreateRequest {
    
    @NotBlank(message = "职位标题不能为空")
    private String title;
    
    private String description;
    private String requirements;
    private String responsibilities;
    
    @NotBlank(message = "工作地点不能为空")
    private String location;
    
    @NotBlank(message = "工作类型不能为空")
    private String jobType;
    
    private String experienceLevel;
    private String salaryRange;
    private Double minSalary;
    private Double maxSalary;
    private String currency;
    
    @NotNull(message = "公司ID不能为空")
    private Long companyId;
    
    private Long categoryId;
    private Set<Long> skillIds;
    private LocalDateTime applicationDeadline;
    private Integer vacancies;
    private Boolean isFeatured;
    private Boolean isUrgent;
}
