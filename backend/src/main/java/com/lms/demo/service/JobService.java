package com.lms.demo.service;

import com.lms.demo.model.Job;
import com.lms.demo.model.Job.JobStatus;
import com.lms.demo.model.Job.JobType;
import com.lms.demo.model.User;
import com.lms.demo.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;


@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;


    /**
     * Get all OPEN jobs.
     */
    public List<Job> getAllOpenJobs() {
        log.info("Fetching all OPEN jobs");
        return jobRepository.findByStatus(JobStatus.OPEN);
    }

    /**
     * Search OPEN jobs by title keyword.
     */
    public List<Job> searchOpenJobsByTitle(String keyword) {
        log.info("Searching OPEN jobs by title keyword: {}", keyword);
        return jobRepository.findByStatusAndTitleContainingIgnoreCase(JobStatus.OPEN, keyword);
    }

    /**
     * Search OPEN jobs by company keyword.
     */
    public List<Job> searchOpenJobsByCompany(String keyword) {
        log.info("Searching OPEN jobs by company keyword: {}", keyword);
        return jobRepository.findByStatusAndCompanyContainingIgnoreCase(JobStatus.OPEN, keyword);
    }

    /**
     * Search OPEN jobs by location keyword.
     */
    public List<Job> searchOpenJobsByLocation(String keyword) {
        log.info("Searching OPEN jobs by location keyword: {}", keyword);
        return jobRepository.findByStatusAndLocationContainingIgnoreCase(JobStatus.OPEN, keyword);
    }

    /**
     * Filter OPEN jobs by job type (FULL_TIME / PART_TIME).
     */
    public List<Job> getOpenJobsByType(JobType jobType) {
        log.info("Fetching OPEN jobs by type: {}", jobType);
        return jobRepository.findByStatusAndJobType(JobStatus.OPEN, jobType);
    }

    /**
     * Get a single job by id.
     * Throws NoSuchElementException if not found.
     */
    public Job getJobById(Long jobId) {
        log.info("Fetching job details for id={}", jobId);
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new NoSuchElementException("Job not found with id " + jobId));
    }

    // -------------------- Admin Methods --------------------

    /**
     * Create a new job (admin only).
     */
    public Job createNewJob(Job job, User adminUser) {
        log.info("Creating new job: {} by admin userId={}", job.getTitle(), adminUser.getId());

        if (job.getTitle() == null || job.getTitle().isBlank()) {
            throw new IllegalArgumentException("Job title is required");
        }
        if (job.getCompany() == null || job.getCompany().isBlank()) {
            throw new IllegalArgumentException("Company name is required");
        }
        if (job.getLocation() == null || job.getLocation().isBlank()) {
            throw new IllegalArgumentException("Location is required");
        }
        if (job.getJobType() == null) {
            throw new IllegalArgumentException("Job type is required (FULL_TIME or PART_TIME)");
        }

        job.setId(null); // Ensure it's a new record
        job.setStatus(JobStatus.OPEN);
        job.setCreatedBy(adminUser);

        return jobRepository.save(job);
    }

    /**
     * Update an existing job (admin only).
     */
    public Job updateJobDetails(Long jobId, Job updatedJob) {
        log.info("Updating job with id={}", jobId);

        Job existingJob = jobRepository.findById(jobId)
                .orElseThrow(() -> new NoSuchElementException("Job not found with id " + jobId));

        if (updatedJob.getTitle() != null && !updatedJob.getTitle().isBlank()) {
            existingJob.setTitle(updatedJob.getTitle());
        }
        if (updatedJob.getCompany() != null && !updatedJob.getCompany().isBlank()) {
            existingJob.setCompany(updatedJob.getCompany());
        }
        if (updatedJob.getLocation() != null && !updatedJob.getLocation().isBlank()) {
            existingJob.setLocation(updatedJob.getLocation());
        }
        if (updatedJob.getDescription() != null && !updatedJob.getDescription().isBlank()) {
            existingJob.setDescription(updatedJob.getDescription());
        }
        if (updatedJob.getJobType() != null) {
            existingJob.setJobType(updatedJob.getJobType());
        }
        if (updatedJob.getSalary() != null) {
            existingJob.setSalary(updatedJob.getSalary());
        }
        if (updatedJob.getStatus() != null) {
            existingJob.setStatus(updatedJob.getStatus());
        }

        return jobRepository.save(existingJob);
    }

    /**
     * Close a job (soft delete). Applications remain safe.
     */
    public void closeJob(Long jobId) {
        log.info("Closing job with id={}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NoSuchElementException("Job not found with id " + jobId));

        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);
    }
}
