package com.jobsearch.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * 雇主/企业资料实体
 * 存储企业的详细信息和资质
 */
@Entity
@Table(name = "employer_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String companyName;

    @Column(length = 50)
    private String companySize;

    @Column(length = 50)
    private String industry;

    @Column(length = 50)
    private String companyType;

    @Column(length = 255)
    private String companyLogo;

    @Column(length = 255)
    private String website;

    @Column(length = 100)
    private String location;

    @Column(length = 500)
    private String address;

    @Column(columnDefinition = "TEXT")
    private String companyDescription;

    @Column(length = 50)
    private String contactName;

    @Column(length = 20)
    private String contactPhone;

    @Column(length = 100)
    private String contactEmail;

    @Column(length = 100)
    private String businessLicense;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VerificationStatus verificationStatus;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public enum VerificationStatus {
        PENDING,      // 待审核
        VERIFIED,     // 已认证
        REJECTED      // 已拒绝
    }
}
