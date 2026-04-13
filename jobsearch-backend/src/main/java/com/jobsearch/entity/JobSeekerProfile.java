package com.jobsearch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 求职者个人资料实体
 * 存储求职者的详细个人信息
 */
@Entity
@Table(name = "job_seeker_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSeekerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(length = 10)
    private String gender;

    private LocalDate birthDate;

    @Column(length = 100)
    private String location;

    @Column(length = 50)
    private String education;

    @Column(length = 100)
    private String school;

    @Column(length = 100)
    private String major;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    @Column(length = 50)
    private String workExperience;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(columnDefinition = "TEXT")
    private String selfIntroduction;

    @Column(length = 255)
    private String resumeUrl;

    @Column(length = 50)
    private String expectedPosition;

    @Column(length = 50)
    private String expectedSalary;

    @Column(length = 100)
    private String expectedLocation;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
