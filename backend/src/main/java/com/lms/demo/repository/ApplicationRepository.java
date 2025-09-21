package com.lms.demo.repository;

import com.lms.demo.model.Application;
import com.lms.demo.model.Application.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    // Prevent duplicate applications for a user-job pair
    boolean existsByUser_IdAndJob_Id(Long userId, Long jobId);

    // "My Applications"
    List<Application> findByUser_Id(Long userId);

    // Ownership-safe fetch (for withdraw/update)
    Optional<Application> findByIdAndUser_Id(Long applicationId, Long userId);

    // Admin/simple listing of applications for a job
    List<Application> findByJob_Id(Long jobId);

    // ✅ Optional quick filter by status for "My Applications" page
    List<Application> findByUser_IdAndStatus(Long userId, ApplicationStatus status);
}
