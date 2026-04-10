package com.placement.controller;

import com.placement.model.Application;
import com.placement.model.Job;
import com.placement.model.User;
import com.placement.repository.ApplicationRepository;
import com.placement.repository.JobRepository;
import com.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ApplicationController {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;

    @GetMapping("/student/{studentId}")
    public List<Application> getStudentApplications(@PathVariable Long studentId) {
        User student = userRepository.findById(studentId).orElseThrow();
        return applicationRepository.findByStudent(student);
    }

    @GetMapping("/employer/{employerId}")
    public List<Application> getEmployerApplicants(@PathVariable Long employerId) {
        User employer = userRepository.findById(employerId).orElseThrow();
        List<Job> jobs = jobRepository.findByEmployer(employer);
        return applicationRepository.findByJobIn(jobs);
    }

    @GetMapping
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> apply(@RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(body.get("studentId").toString());
        Long jobId = Long.valueOf(body.get("jobId").toString());

        User student = userRepository.findById(studentId).orElseThrow();
        Job job = jobRepository.findById(jobId).orElseThrow();

        Application app = new Application();
        app.setStudent(student);
        app.setJob(job);
        if (body.get("cgpa") != null) app.setCgpa(Double.valueOf(body.get("cgpa").toString()));
        if (body.get("skills") != null) app.setSkills(body.get("skills").toString());

        job.setApplicants(job.getApplicants() + 1);
        jobRepository.save(job);

        return ResponseEntity.ok(applicationRepository.save(app));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Application app = applicationRepository.findById(id).orElseThrow();
        app.setStatus(body.get("status"));
        return ResponseEntity.ok(applicationRepository.save(app));
    }
}
