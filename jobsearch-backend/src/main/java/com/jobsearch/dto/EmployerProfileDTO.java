package com.jobsearch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 雇主资料数据传输对象
 */
public class EmployerProfileDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "公司名称不能为空")
        @Size(max = 100, message = "公司名称长度不能超过100个字符")
        private String companyName;

        @Size(max = 50, message = "公司规模长度不能超过50个字符")
        private String companySize;

        @Size(max = 50, message = "行业长度不能超过50个字符")
        private String industry;

        @Size(max = 50, message = "公司类型长度不能超过50个字符")
        private String companyType;

        private String companyLogo;

        @Size(max = 255, message = "网站长度不能超过255个字符")
        private String website;

        @Size(max = 100, message = "所在地长度不能超过100个字符")
        private String location;

        @Size(max = 500, message = "详细地址长度不能超过500个字符")
        private String address;

        private String companyDescription;

        @Size(max = 50, message = "联系人姓名长度不能超过50个字符")
        private String contactName;

        @Size(max = 20, message = "联系人电话长度不能超过20个字符")
        private String contactPhone;

        @Size(max = 100, message = "联系人邮箱长度不能超过100个字符")
        private String contactEmail;

        @Size(max = 100, message = "营业执照长度不能超过100个字符")
        private String businessLicense;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long userId;
        private String companyName;
        private String companySize;
        private String industry;
        private String companyType;
        private String companyLogo;
        private String website;
        private String location;
        private String address;
        private String companyDescription;
        private String contactName;
        private String contactPhone;
        private String contactEmail;
        private String businessLicense;
        private String verificationStatus;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminUpdateRequest {
        private String verificationStatus;
    }
}
