package com.placement.controller;

import com.placement.model.Job;
import com.placement.model.User;
import com.placement.repository.JobRepository;
import com.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class JobController {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @GetMapping("/employer/{employerId}")
    public List<Job> getJobsByEmployer(@PathVariable Long employerId) {
        User employer = userRepository.findById(employerId).orElseThrow();
        return jobRepository.findByEmployer(employer);
    }

    @PostMapping
    public ResponseEntity<?> createJob(@RequestBody Map<String, Object> body) {
        Long employerId = Long.valueOf(body.get("employerId").toString());
        User employer = userRepository.findById(employerId).orElseThrow();

        Job job = new Job();
        job.setCompany(body.get("company").toString());
        job.setPosition(body.get("position").toString());
        job.setLocation(body.get("location").toString());
        job.setSalary(body.get("salary").toString());
        job.setType(body.get("type").toString());
        job.setPosted("Just now");
        job.setEmployer(employer);

        return ResponseEntity.ok(jobRepository.save(job));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id) {
        jobRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Job deleted"));
    }
}
