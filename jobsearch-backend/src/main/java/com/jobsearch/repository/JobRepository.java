package com.jobsearch.repository;

import com.jobsearch.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 职位数据访问层
 */
@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    Page<Job> findByEmployerId(Long employerId, Pageable pageable);

    Page<Job> findByStatus(Job.JobStatus status, Pageable pageable);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' AND " +
           "(:keyword IS NULL OR j.title LIKE %:keyword% OR j.companyName LIKE %:keyword%) AND " +
           "(:location IS NULL OR j.location LIKE %:location%) AND " +
           "(:industry IS NULL OR j.industry = :industry) AND " +
           "(:jobType IS NULL OR j.jobType = :jobType) AND " +
           "(:experience IS NULL OR j.experienceRequired = :experience) AND " +
           "(:education IS NULL OR j.educationRequired = :education)")
    Page<Job> searchJobs(@Param("keyword") String keyword,
                         @Param("location") String location,
                         @Param("industry") String industry,
                         @Param("jobType") String jobType,
                         @Param("experience") String experience,
                         @Param("education") String education,
                         Pageable pageable);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' ORDER BY j.createdAt DESC")
    List<Job> findLatestJobs(Pageable pageable);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' ORDER BY j.viewCount DESC")
    List<Job> findHotJobs(Pageable pageable);

    long countByEmployerId(Long employerId);

    long countByStatus(Job.JobStatus status);

    @Query("SELECT COUNT(j) FROM Job j WHERE DATE(j.createdAt) = CURRENT_DATE")
    long countTodayNewJobs();
}
