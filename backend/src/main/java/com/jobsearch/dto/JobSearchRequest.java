package com.jobsearch.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSearchRequest {
    
    private String keyword;
    private String location;
    private String jobType;
    private String experienceLevel;
    private Long categoryId;
    private Double minSalary;
    private Double maxSalary;
    private Long companyId;
    private String sortBy;
    private String sortDirection;
    private Integer page;
    private Integer size;
    
    public int getPage() {
        return page != null && page >= 0 ? page : 0;
    }
    
    public int getSize() {
        return size != null && size > 0 ? size : 10;
    }
    
    public String getSortBy() {
        return sortBy != null ? sortBy : "createdAt";
    }
    
    public String getSortDirection() {
        return sortDirection != null ? sortDirection : "DESC";
    }
}
