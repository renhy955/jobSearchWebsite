package com.jobsearch.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationCreateRequest {
    
    @NotNull(message = "职位ID不能为空")
    private Long jobId;
    
    private String coverLetter;
    private String resumeUrl;
    private Double expectedSalary;
}
