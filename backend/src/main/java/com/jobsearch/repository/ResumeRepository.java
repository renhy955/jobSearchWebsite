package com.jobsearch.repository;

import com.jobsearch.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {
    
    List<Resume> findByUserId(Long userId);
    
    Optional<Resume> findByUserIdAndIsPrimaryTrue(Long userId);
    
    Optional<Resume> findByIdAndUserId(Long id, Long userId);
    
    @Modifying
    @Query("UPDATE Resume r SET r.isPrimary = :isPrimary WHERE r.user.id = :userId")
    void updateIsPrimaryByUserId(@Param("isPrimary") Boolean isPrimary, @Param("userId") Long userId);
}
