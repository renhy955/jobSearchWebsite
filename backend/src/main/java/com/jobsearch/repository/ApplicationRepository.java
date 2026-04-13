package com.jobsearch.repository;

import com.jobsearch.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    List<Application> findByApplicantId(Long applicantId);
    
    Page<Application> findByApplicantId(Long applicantId, Pageable pageable);
    
    List<Application> findByJobId(Long jobId);
    
    Page<Application> findByJobId(Long jobId, Pageable pageable);
    
    Optional<Application> findByJobIdAndApplicantId(Long jobId, Long applicantId);
    
    Boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);
    
    @Query("SELECT a FROM Application a WHERE a.job.company.id = :companyId")
    Page<Application> findByCompanyId(@Param("companyId") Long companyId, Pageable pageable);
    
    @Query("SELECT a FROM Application a WHERE a.job.company.id = :companyId AND a.status = :status")
    List<Application> findByCompanyIdAndStatus(@Param("companyId") Long companyId, @Param("status") Application.ApplicationStatus status);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.company.id = :companyId")
    Long countByCompanyId(@Param("companyId") Long companyId);
    
    @Query("SELECT COUNT(a) FROM Application a WHERE a.applicant.id = :applicantId")
    Long countByApplicantId(@Param("applicantId") Long applicantId);
}
