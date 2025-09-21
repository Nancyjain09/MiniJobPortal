package com.lms.demo.service;

import com.lms.demo.model.Application;
import com.lms.demo.model.Application.ApplicationStatus;
import com.lms.demo.model.Job;
import com.lms.demo.model.Job.JobStatus;
import com.lms.demo.model.User;
import com.lms.demo.repository.ApplicationRepository;
import com.lms.demo.repository.JobRepository;
import com.lms.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Beginner-friendly ApplicationService:
 * - Simple methods with clear names
 * - Only derived repository methods (no JPQL/native SQL)
 * - Proper validation and meaningful error messages
 * - Logging for debugging and tracking
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    /**
     * Apply for a job.
     * Steps:
     * 1) Check user exists
     * 2) Check job exists and is OPEN
     * 3) Prevent duplicate applications
     * 4) Save application with SUBMITTED status
     */
    public Application applyForJob(Long userId, Long jobId, String resumeUrl, String coverLetter) {
        log.info("User {} is applying for job {}", userId, jobId);

        // 1) Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id " + userId));

        // 2) Validate job (must be OPEN)
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NoSuchElementException("Job not found with id " + jobId));
        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalStateException("Job is closed and not accepting applications");
        }

        // 3) Prevent duplicates (also enforced by DB unique key)
        boolean alreadyApplied = applicationRepository.existsByUser_IdAndJob_Id(userId, jobId);
        if (alreadyApplied) {
            throw new IllegalStateException("You have already applied to this job");
        }

        // 4) Save
        Application app = Application.builder()
                .user(user)
                .job(job)
                .resumeUrl(resumeUrl)
                .coverLetter(coverLetter)
                .status(ApplicationStatus.SUBMITTED)
                .build();

        Application saved = applicationRepository.save(app);
        log.info("Application created: appId={}, userId={}, jobId={}", saved.getId(), userId, jobId);
        return saved;
    }

    /**
     * Get all applications for the logged-in user ("My Applications").
     */
    public List<Application> getMyApplications(Long userId) {
        log.info("Fetching applications for user {}", userId);
        return applicationRepository.findByUser_Id(userId);
    }

    /**
     * Withdraw an application.
     * Only the owner (userId) can withdraw.
     */
    public Application withdrawApplication(Long applicationId, Long userId) {
        log.info("User {} is withdrawing application {}", userId, applicationId);

        // Ownership-safe fetch
        Application application = applicationRepository.findByIdAndUser_Id(applicationId, userId)
                .orElseThrow(() -> new NoSuchElementException("Application not found for this user"));

        if (application.getStatus() == ApplicationStatus.WITHDRAWN) {
            throw new IllegalStateException("Application is already withdrawn");
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);
        Application saved = applicationRepository.save(application);
        log.info("Application withdrawn: appId={}", saved.getId());
        return saved;
    }

    /**
     * (Admin) Get all applications for a specific job.
     * Controller should ensure only ADMIN can call this.
     */
    public List<Application> getApplicationsForJob(Long jobId) {
        log.info("Fetching applications for job {}", jobId);
        // Optional: check job exists to return a clear 404-style message
        jobRepository.findById(jobId)
                .orElseThrow(() -> new NoSuchElementException("Job not found with id " + jobId));

        return applicationRepository.findByJob_Id(jobId);
    }

    /**
     * Helper for UI: can current user apply to a job?
     * Returns false if job is closed or duplicate exists.
     */
    public boolean canUserApply(Long userId, Long jobId) {
        log.info("Checking if user {} can apply to job {}", userId, jobId);

        // Job must be OPEN
        boolean isOpen = jobRepository.existsByIdAndStatus(jobId, JobStatus.OPEN);
        if (!isOpen) return false;

        // Must not have applied already
        boolean alreadyApplied = applicationRepository.existsByUser_IdAndJob_Id(userId, jobId);
        return !alreadyApplied;
    }
}
