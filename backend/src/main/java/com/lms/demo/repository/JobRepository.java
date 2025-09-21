package com.lms.demo.repository;

import com.lms.demo.model.Job;
import com.lms.demo.model.Job.JobStatus;
import com.lms.demo.model.Job.JobType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    // Quick checks
    boolean existsByIdAndStatus(Long id, JobStatus status);

    // Public board: only OPEN jobs
    List<Job> findByStatus(JobStatus status);

    // Filtering by type
    List<Job> findByStatusAndJobType(JobStatus status, JobType jobType);

    // Search by title (case-insensitive contains)
    List<Job> findByStatusAndTitleContainingIgnoreCase(JobStatus status, String title);

    // Search by company (case-insensitive contains)
    List<Job> findByStatusAndCompanyContainingIgnoreCase(JobStatus status, String company);

    // Search by location (case-insensitive contains)
    List<Job> findByStatusAndLocationContainingIgnoreCase(JobStatus status, String location);
}
