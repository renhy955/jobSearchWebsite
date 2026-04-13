package com.jobsearch.repository;

import com.jobsearch.entity.JobCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobCategoryRepository extends JpaRepository<JobCategory, Long> {
    
    Optional<JobCategory> findByName(String name);
    
    List<JobCategory> findByParentId(Long parentId);
    
    List<JobCategory> findByParentIdIsNull();
    
    List<JobCategory> findByIsActiveTrue();
    
    List<JobCategory> findByIsActiveTrueOrderBySortOrderAsc();
}
