package com.jobsearch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 职位实体类
 * 存储职位发布的详细信息
 */
@Entity
@Table(name = "jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;

    @Column(nullable = false, length = 100)
    private String companyName;

    @Column(length = 50)
    private String industry;

    @Column(length = 50)
    private String jobType;

    @Column(length = 50)
    private String experienceRequired;

    @Column(length = 50)
    private String educationRequired;

    @Column(length = 50)
    private String salaryMin;

    @Column(length = 50)
    private String salaryMax;

    @Column(length = 100)
    private String location;

    @Column(length = 500)
    private String address;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String requirements;

    @Column(columnDefinition = "TEXT")
    private String benefits;

    @Column(name = "recruit_number")
    private Integer recruitNumber;

    @Column(name = "deadline")
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status;

    @Column(name = "view_count")
    private Integer viewCount;

    @Column(name = "apply_count")
    private Integer applyCount;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum JobStatus {
        ACTIVE,       // 招聘中
        PAUSED,       // 已暂停
        CLOSED,       // 已结束
        DELETED       // 已删除
    }

    @PrePersist
    public void prePersist() {
        if (viewCount == null) {
            viewCount = 0;
        }
        if (applyCount == null) {
            applyCount = 0;
        }
    }
}
