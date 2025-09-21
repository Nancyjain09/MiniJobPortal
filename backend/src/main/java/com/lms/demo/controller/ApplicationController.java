package com.lms.demo.controller;

import com.lms.demo.model.Application;
import com.lms.demo.model.User;
import com.lms.demo.repository.UserRepository;
import com.lms.demo.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;


@Slf4j
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    // ----------------------------- USER ENDPOINTS -----------------------------

    @PostMapping
    public ResponseEntity<Application> applyForJob(@RequestBody ApplyRequest request,
                                                   Authentication authentication) {
        User currentUser = getCurrentUserOrThrow(authentication);

        // Basic validation (frontend should also validate)
        if (request.getJobId() == null) {
            throw new IllegalArgumentException("jobId is required");
        }

        Application saved = applicationService.applyForJob(
                currentUser.getId(),
                request.getJobId(),
                request.getResumeUrl(),
                request.getCoverLetter()
        );
        return ResponseEntity.ok(saved);
    }

    /**
     * Get "My Applications" (logged-in user).
     */
    @GetMapping("/myApplications")
    public ResponseEntity<List<Application>> getMyApplications(Authentication authentication) {
        User currentUser = getCurrentUserOrThrow(authentication);
        List<Application> apps = applicationService.getMyApplications(currentUser.getId());
        return ResponseEntity.ok(apps);
    }

    /**
     * Withdraw my application (logged-in user).
     */
    @PostMapping("/{applicationId}/withdraw")
    public ResponseEntity<Application> withdrawMyApplication(@PathVariable Long applicationId,
                                                             Authentication authentication) {
        User currentUser = getCurrentUserOrThrow(authentication);
        Application updated = applicationService.withdrawApplication(applicationId, currentUser.getId());
        return ResponseEntity.ok(updated);
    }

    // ----------------------------- ADMIN ENDPOINTS -----------------------------

    /**
     * ADMIN: List all applications for a specific job.
     */
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> getApplicationsForJob(@PathVariable Long jobId,
                                                                   Authentication authentication) {
        User admin = getCurrentUserOrThrow(authentication);
        ensureAdmin(admin);
        List<Application> apps = applicationService.getApplicationsForJob(jobId);
        return ResponseEntity.ok(apps);
    }

    // ----------------------------- HELPERS -----------------------------

    private User getCurrentUserOrThrow(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("Unauthenticated: login required");
        }
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found for email " + email));
    }

    private void ensureAdmin(User user) {
        if (user.getRole() == null || !"ADMIN".equals(user.getRole().name())) {
            throw new IllegalStateException("Access denied: admin role required");
        }
    }

    // ----------------------------- DTOs -----------------------------

    /**
     * Minimal request body for applying to a job.
     * Keep DTOs simple and self-explanatory.
     */
    public static class ApplyRequest {
        private Long jobId;
        private String resumeUrl;
        private String coverLetter;

        public Long getJobId() { return jobId; }
        public void setJobId(Long jobId) { this.jobId = jobId; }

        public String getResumeUrl() { return resumeUrl; }
        public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }

        public String getCoverLetter() { return coverLetter; }
        public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    }
}
