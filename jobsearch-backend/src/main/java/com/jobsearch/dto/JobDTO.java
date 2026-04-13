package com.jobsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 职位数据传输对象
 */
public class JobDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "职位标题不能为空")
        @Size(max = 100, message = "职位标题长度不能超过100个字符")
        private String title;

        @NotBlank(message = "公司名称不能为空")
        @Size(max = 100, message = "公司名称长度不能超过100个字符")
        private String companyName;

        @Size(max = 50, message = "行业长度不能超过50个字符")
        private String industry;

        @Size(max = 50, message = "职位类型长度不能超过50个字符")
        private String jobType;

        @Size(max = 50, message = "经验要求长度不能超过50个字符")
        private String experienceRequired;

        @Size(max = 50, message = "学历要求长度不能超过50个字符")
        private String educationRequired;

        @Size(max = 50, message = "最低薪资长度不能超过50个字符")
        private String salaryMin;

        @Size(max = 50, message = "最高薪资长度不能超过50个字符")
        private String salaryMax;

        @Size(max = 100, message = "工作地点长度不能超过100个字符")
        private String location;

        @Size(max = 500, message = "详细地址长度不能超过500个字符")
        private String address;

        @NotBlank(message = "职位描述不能为空")
        private String description;

        private String requirements;

        private String benefits;

        private Integer recruitNumber;

        private LocalDate deadline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @Size(max = 100, message = "职位标题长度不能超过100个字符")
        private String title;

        @Size(max = 50, message = "行业长度不能超过50个字符")
        private String industry;

        @Size(max = 50, message = "职位类型长度不能超过50个字符")
        private String jobType;

        @Size(max = 50, message = "经验要求长度不能超过50个字符")
        private String experienceRequired;

        @Size(max = 50, message = "学历要求长度不能超过50个字符")
        private String educationRequired;

        @Size(max = 50, message = "最低薪资长度不能超过50个字符")
        private String salaryMin;

        @Size(max = 50, message = "最高薪资长度不能超过50个字符")
        private String salaryMax;

        @Size(max = 100, message = "工作地点长度不能超过100个字符")
        private String location;

        @Size(max = 500, message = "详细地址长度不能超过500个字符")
        private String address;

        private String description;

        private String requirements;

        private String benefits;

        private Integer recruitNumber;

        private LocalDate deadline;

        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private Long employerId;
        private String companyName;
        private String industry;
        private String jobType;
        private String experienceRequired;
        private String educationRequired;
        private String salaryMin;
        private String salaryMax;
        private String salaryRange;
        private String location;
        private String address;
        private String description;
        private String requirements;
        private String benefits;
        private Integer recruitNumber;
        private LocalDate deadline;
        private String status;
        private Integer viewCount;
        private Integer applyCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchRequest {
        private String keyword;
        private String location;
        private String industry;
        private String jobType;
        private String experience;
        private String education;
        private String sortBy;
        private String sortOrder;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ListResponse {
        private Long id;
        private String title;
        private String companyName;
        private String location;
        private String salaryMin;
        private String salaryMax;
        private String salaryRange;
        private String jobType;
        private String experienceRequired;
        private String educationRequired;
        private Integer applyCount;
        private LocalDateTime createdAt;
    }
}
