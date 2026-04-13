package com.jobsearch.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyDTO {
    
    private Long id;
    private String name;
    private String industry;
    private String location;
    private String website;
    private String logo;
    private String description;
    private String size;
    private Integer foundedYear;
    private Boolean isVerified;
    private LocalDateTime createdAt;
}
