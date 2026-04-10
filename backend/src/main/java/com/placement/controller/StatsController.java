package com.placement.controller;

import com.placement.model.Job;
import com.placement.model.User;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.JobRepository;
import com.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class StatsController {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    @GetMapping("/admin")
    public Map<String, Object> adminStats() {
        return Map.of(
            "totalUsers", userRepository.count(),
            "activeJobs", jobRepository.count(),
            "companies", userRepository.findAll().stream().filter(u -> u.getRole() == User.Role.employer).count(),
            "placements", applicationRepository.countByStatus("Hired")
        );
    }

    @GetMapping("/student/{studentId}")
    public Map<String, Object> studentStats(@PathVariable Long studentId) {
        User student = userRepository.findById(studentId).orElseThrow();
        var apps = applicationRepository.findByStudent(student);
        return Map.of(
            "applications", apps.size(),
            "shortlisted", apps.stream().filter(a -> a.getStatus().equals("Shortlisted")).count(),
            "interviews", apps.stream().filter(a -> a.getStatus().equals("Interview")).count(),
            "offers", apps.stream().filter(a -> a.getStatus().equals("Hired")).count()
        );
    }

    @GetMapping("/employer/{employerId}")
    public Map<String, Object> employerStats(@PathVariable Long employerId) {
        User employer = userRepository.findById(employerId).orElseThrow();
        List<Job> jobs = jobRepository.findByEmployer(employer);
        var applicants = applicationRepository.findByJobIn(jobs);
        return Map.of(
            "jobsPosted", jobs.size(),
            "totalApplicants", applicants.size(),
            "shortlisted", applicants.stream().filter(a -> a.getStatus().equals("Shortlisted")).count(),
            "hired", applicants.stream().filter(a -> a.getStatus().equals("Hired")).count()
        );
    }

    @GetMapping("/officer")
    public Map<String, Object> officerStats() {
        long hired = applicationRepository.countByStatus("Hired");
        long total = userRepository.findAll().stream().filter(u -> u.getRole() == User.Role.student).count();
        String rate = total > 0 ? (hired * 100 / total) + "%" : "0%";
        return Map.of(
            "totalPlacements", hired,
            "placementRate", rate,
            "avgPackage", "8.5 LPA",
            "topPackage", "25 LPA"
        );
    }
}
