package com.jobsearch.repository;

import com.jobsearch.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    
    Page<Job> findByStatus(Job.JobStatus status, Pageable pageable);
    
    Page<Job> findByCompanyId(Long companyId, Pageable pageable);
    
    Page<Job> findByCategoryId(Long categoryId, Pageable pageable);
    
    List<Job> findByIsFeaturedTrue();
    
    List<Job> findByIsUrgentTrue();
    
    @Query("SELECT j FROM Job j WHERE j.status = 'ACTIVE' AND j.applicationDeadline >= :now")
    List<Job> findActiveJobs(@Param("now") LocalDateTime now);
    
    @Query("SELECT j FROM Job j JOIN j.skills s WHERE s.id = :skillId AND j.status = 'ACTIVE'")
    Page<Job> findBySkillId(@Param("skillId") Long skillId, Pageable pageable);
    
    @Query("SELECT DISTINCT j.location FROM Job j WHERE j.location IS NOT NULL ORDER BY j.location")
    List<String> findAllLocations();
    
    @Query("SELECT DISTINCT j.jobType FROM Job j WHERE j.jobType IS NOT NULL ORDER BY j.jobType")
    List<String> findAllJobTypes();
    
    @Query("SELECT DISTINCT j.experienceLevel FROM Job j WHERE j.experienceLevel IS NOT NULL ORDER BY j.experienceLevel")
    List<String> findAllExperienceLevels();
    
    @Modifying
    @Query("UPDATE Job j SET j.viewsCount = j.viewsCount + 1 WHERE j.id = :id")
    void incrementViewsCount(@Param("id") Long id);
    
    @Modifying
    @Query("UPDATE Job j SET j.applicationsCount = j.applicationsCount + 1 WHERE j.id = :id")
    void incrementApplicationsCount(@Param("id") Long id);
    
    @Query("SELECT COUNT(j) FROM Job j WHERE j.company.id = :companyId AND j.status = :status")
    Long countByCompanyIdAndStatus(@Param("companyId") Long companyId, @Param("status") Job.JobStatus status);
}
