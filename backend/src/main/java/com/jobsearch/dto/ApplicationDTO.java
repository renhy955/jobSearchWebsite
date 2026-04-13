package com.jobsearch.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationDTO {
    
    private Long id;
    private JobDTO job;
    private UserDTO applicant;
    private String coverLetter;
    private String resumeUrl;
    private Double expectedSalary;
    private String status;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
    private LocalDateTime reviewedAt;
    private UserDTO reviewedBy;
    private String notes;
}
