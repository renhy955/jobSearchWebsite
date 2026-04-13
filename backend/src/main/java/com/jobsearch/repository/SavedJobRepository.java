package com.jobsearch.repository;

import com.jobsearch.entity.SavedJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    
    List<SavedJob> findByUserId(Long userId);
    
    Page<SavedJob> findByUserId(Long userId, Pageable pageable);
    
    Optional<SavedJob> findByUserIdAndJobId(Long userId, Long jobId);
    
    Boolean existsByUserIdAndJobId(Long userId, Long jobId);
    
    void deleteByUserIdAndJobId(Long userId, Long jobId);
}
