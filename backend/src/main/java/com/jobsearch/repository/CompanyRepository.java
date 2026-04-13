package com.jobsearch.repository;

import com.jobsearch.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    
    List<Company> findByIndustry(String industry);
    
    List<Company> findByLocationContainingIgnoreCase(String location);
    
    Optional<Company> findByOwnerId(Long ownerId);
    
    List<Company> findByIsVerifiedTrue();
    
    @Query("SELECT c FROM Company c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Company> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT DISTINCT c.industry FROM Company c WHERE c.industry IS NOT NULL ORDER BY c.industry")
    List<String> findAllIndustries();
}
