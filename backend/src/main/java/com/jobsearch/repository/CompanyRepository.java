package com.jobsearch.repository;

import com.jobsearch.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findByEmployerId(Long employerId);
    Optional<Company> findByName(String name);
}