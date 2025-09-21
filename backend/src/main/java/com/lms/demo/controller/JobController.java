package com.lms.demo.controller;

import com.lms.demo.model.Job;
import com.lms.demo.model.Job.JobType;
import com.lms.demo.model.User;
import com.lms.demo.repository.UserRepository;
import com.lms.demo.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;


@Slf4j
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final UserRepository userRepository;

    // ----------------------------- PUBLIC -----------------------------

    /**
     * Public: List/search OPEN jobs.
     * Optional query params:
     * - q: searches in title/company/location (contains, case-insensitive)
     * - company: filter by company (contains)
     * - location: filter by location (contains)
     * - jobType: FULL_TIME or PART_TIME
     *
     * NOTE: To keep it beginner-friendly, we do simple in-memory filtering here.
     */
    @GetMapping
    public ResponseEntity<List<Job>> listOpenJobs(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String jobType
    ) {
        log.info("GET /api/jobs q='{}' company='{}' location='{}' jobType='{}'",
                q, company, location, jobType);

        // Start with all OPEN jobs
        List<Job> result = new ArrayList<>(jobService.getAllOpenJobs());

        // Filter by jobType, if provided
        if (jobType != null && !jobType.isBlank()) {
            JobType parsedType = parseJobType(jobType);
            // If you prefer repo-based filtering:
            // result = jobService.getOpenJobsByType(parsedType);
            // But for consistency, we filter the list we already have:
            result = filterByType(result, parsedType);
        }

        // Filter by company, if provided
        if (company != null && !company.isBlank()) {
            result = filterByContains(result, "company", company);
        }

        // Filter by location, if provided
        if (location != null && !location.isBlank()) {
            result = filterByContains(result, "location", location);
        }

        // Free-text q: search in title, company, and location
        if (q != null && !q.isBlank()) {
            result = filterByQuery(result, q);
        }

        return ResponseEntity.ok(result);
    }

    /**
     * Public: Get job details by id.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Job> getJob(@PathVariable Long id) {
        log.info("GET /api/jobs/{}", id);
        Job job = jobService.getJobById(id);
        return ResponseEntity.ok(job);
    }

    // ----------------------------- ADMIN -----------------------------

    /**
     * Admin: Create a new job.
     * Reads current user from Authentication (expects email as username).
     */
    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody Job job, Authentication authentication) {
        User admin = getCurrentUserOrThrow(authentication);
        ensureAdmin(admin);

        Job saved = jobService.createNewJob(job, admin);
        return ResponseEntity.ok(saved);
    }

    /**
     * Admin: Update a job (partial update supported).
     */
    @PutMapping("/{id}")
    public ResponseEntity<Job> updateJob(@PathVariable Long id,
                                         @RequestBody Job updates,
                                         Authentication authentication) {
        User admin = getCurrentUserOrThrow(authentication);
        ensureAdmin(admin);

        Job saved = jobService.updateJobDetails(id, updates);
        return ResponseEntity.ok(saved);
    }

    /**
     * Admin: Close a job (soft delete → status=CLOSED).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> closeJob(@PathVariable Long id, Authentication authentication) {
        User admin = getCurrentUserOrThrow(authentication);
        ensureAdmin(admin);

        jobService.closeJob(id);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------- HELPERS -----------------------------

    private JobType parseJobType(String value) {
        try {
            return JobType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new IllegalArgumentException("jobType must be FULL_TIME or PART_TIME");
        }
    }

    private List<Job> filterByType(List<Job> input, JobType type) {
        List<Job> out = new ArrayList<>();
        for (Job j : input) {
            if (j.getJobType() == type) {
                out.add(j);
            }
        }
        return out;
    }

    private List<Job> filterByContains(List<Job> input, String field, String keyword) {
        String term = keyword.trim().toLowerCase(Locale.ROOT);
        List<Job> out = new ArrayList<>();
        for (Job j : input) {
            String value;
            switch (field) {
                case "company" -> value = j.getCompany();
                case "location" -> value = j.getLocation();
                default -> value = "";
            }
            if (value != null && value.toLowerCase(Locale.ROOT).contains(term)) {
                out.add(j);
            }
        }
        return out;
    }

    private List<Job> filterByQuery(List<Job> input, String q) {
        String term = q.trim().toLowerCase(Locale.ROOT);
        List<Job> out = new ArrayList<>();
        for (Job j : input) {
            String title = safeLower(j.getTitle());
            String company = safeLower(j.getCompany());
            String location = safeLower(j.getLocation());
            if ((title != null && title.contains(term)) ||
                (company != null && company.contains(term)) ||
                (location != null && location.contains(term))) {
                out.add(j);
            }
        }
        return out;
    }

    private String safeLower(String s) {
        return (s == null) ? null : s.toLowerCase(Locale.ROOT);
    }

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
}
