package com.jobsearch.repository;

import com.jobsearch.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    /**
     * 统计雇主用户数量
     *
     * @return 雇主数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.userRole = 'EMPLOYER'")
    Long countEmployers();
}