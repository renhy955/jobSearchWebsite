package com.jobsearch.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 职位申请数据传输对象
 */
public class JobApplicationDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "职位ID不能为空")
        private Long jobId;

        private String resumeUrl;

        private String coverLetter;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateStatusRequest {
        @NotNull(message = "状态不能为空")
        private String status;

        private String employerFeedback;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long jobId;
        private String jobTitle;
        private String companyName;
        private Long applicantId;
        private String applicantName;
        private String applicantEmail;
        private String resumeUrl;
        private String coverLetter;
        private String status;
        private String employerFeedback;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime processedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JobSeekerResponse {
        private Long id;
        private Long jobId;
        private String jobTitle;
        private String companyName;
        private String location;
        private String salaryRange;
        private String status;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployerResponse {
        private Long id;
        private Long jobId;
        private String jobTitle;
        private Long applicantId;
        private String applicantName;
        private String applicantEmail;
        private String applicantPhone;
        private String applicantEducation;
        private String applicantExperience;
        private String resumeUrl;
        private String coverLetter;
        private String status;
        private String employerFeedback;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
