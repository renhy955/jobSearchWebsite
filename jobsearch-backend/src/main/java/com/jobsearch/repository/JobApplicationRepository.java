package com.jobsearch.repository;

import com.jobsearch.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 职位申请数据访问层
 */
@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Page<JobApplication> findByApplicantId(Long applicantId, Pageable pageable);

    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.employer.id = :employerId")
    Page<JobApplication> findByEmployerId(@Param("employerId") Long employerId, Pageable pageable);

    @Query("SELECT ja FROM JobApplication ja WHERE ja.job.id = :jobId")
    Page<JobApplication> findByJobId(@Param("jobId") Long jobId, Pageable pageable);

    @Query("SELECT ja FROM JobApplication ja WHERE ja.applicant.id = :applicantId AND ja.job.id = :jobId")
    Optional<JobApplication> findByApplicantIdAndJobId(@Param("applicantId") Long applicantId, @Param("jobId") Long jobId);

    boolean existsByApplicantIdAndJobId(Long applicantId, Long jobId);

    long countByApplicantId(Long applicantId);

    @Query("SELECT COUNT(ja) FROM JobApplication ja WHERE ja.job.employer.id = :employerId")
    long countByEmployerId(@Param("employerId") Long employerId);

    long countByStatus(JobApplication.ApplicationStatus status);

    @Query("SELECT COUNT(ja) FROM JobApplication ja WHERE DATE(ja.createdAt) = CURRENT_DATE")
    long countTodayNewApplications();
}
