package com.jobsearch.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 求职者资料数据传输对象
 */
public class JobSeekerProfileDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @Size(max = 10, message = "性别长度不能超过10个字符")
        private String gender;

        private LocalDate birthDate;

        @Size(max = 100, message = "所在地长度不能超过100个字符")
        private String location;

        @Size(max = 50, message = "学历长度不能超过50个字符")
        private String education;

        @Size(max = 100, message = "学校长度不能超过100个字符")
        private String school;

        @Size(max = 100, message = "专业长度不能超过100个字符")
        private String major;

        private Integer graduationYear;

        @Size(max = 50, message = "工作经验长度不能超过50个字符")
        private String workExperience;

        private String skills;

        private String selfIntroduction;

        private String resumeUrl;

        @Size(max = 50, message = "期望职位长度不能超过50个字符")
        private String expectedPosition;

        @Size(max = 50, message = "期望薪资长度不能超过50个字符")
        private String expectedSalary;

        @Size(max = 100, message = "期望工作地点长度不能超过100个字符")
        private String expectedLocation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private Long userId;
        private String gender;
        private LocalDate birthDate;
        private String location;
        private String education;
        private String school;
        private String major;
        private Integer graduationYear;
        private String workExperience;
        private String skills;
        private String selfIntroduction;
        private String resumeUrl;
        private String expectedPosition;
        private String expectedSalary;
        private String expectedLocation;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
