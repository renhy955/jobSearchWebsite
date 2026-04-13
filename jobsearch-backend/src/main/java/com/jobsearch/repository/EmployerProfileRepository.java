package com.jobsearch.repository;

import com.jobsearch.entity.EmployerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 雇主资料数据访问层
 */
@Repository
public interface EmployerProfileRepository extends JpaRepository<EmployerProfile, Long> {

    Optional<EmployerProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    @Query("SELECT ep FROM EmployerProfile ep WHERE ep.verificationStatus = :status")
    Page<EmployerProfile> findByVerificationStatus(@Param("status") EmployerProfile.VerificationStatus status, Pageable pageable);

    @Query("SELECT ep FROM EmployerProfile ep WHERE " +
           "(:keyword IS NULL OR ep.companyName LIKE %:keyword%)")
    Page<EmployerProfile> searchByCompanyName(@Param("keyword") String keyword, Pageable pageable);

    long countByVerificationStatus(EmployerProfile.VerificationStatus status);
}
