package com.jobsearch.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyCreateRequest {
    
    @NotBlank(message = "公司名称不能为空")
    private String name;
    
    private String industry;
    private String location;
    private String website;
    private String logo;
    private String description;
    private String size;
    private Integer foundedYear;
}
