package com.jobsearch.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobCategoryDTO {
    
    private Long id;
    private String name;
    private String description;
    private String icon;
    private Long parentId;
    private Integer sortOrder;
    private Boolean isActive;
}
