package com.jobsearch.repository;

import com.jobsearch.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    Page<Job> findByStatus(Job.JobStatus status, Pageable pageable);

    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' " +
           "AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:industry IS NULL OR j.industry = :industry) " +
           "AND (:jobType IS NULL OR j.jobType = :jobType)")
    Page<Job> searchJobs(
            @Param("keyword") String keyword,
            @Param("location") String location,
            @Param("industry") String industry,
            @Param("jobType") Job.JobType jobType,
            Pageable pageable
    );

    List<Job> findByCompanyId(Long companyId);

    @Query("SELECT DISTINCT j.industry FROM Job j WHERE j.status = 'ACTIVE'")
    List<String> findAllIndustries();

    @Query("SELECT DISTINCT j.location FROM Job j WHERE j.status = 'ACTIVE'")
    List<String> findAllLocations();

    /**
     * 统计活跃职位数量
     *
     * @return 活跃职位数
     */
    @Query("SELECT COUNT(j) FROM Job j WHERE j.status = 'ACTIVE'")
    Long countActiveJobs();
}