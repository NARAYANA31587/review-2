package com.placement;

import com.placement.model.Job;
import com.placement.model.User;
import com.placement.repository.JobRepository;
import com.placement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class PlacementApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlacementApplication.class, args);
    }

    @Bean
    CommandLineRunner seedData(UserRepository userRepo, JobRepository jobRepo, PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() > 0) return;

            User student = new User();
            student.setName("Demo Student"); student.setEmail("student@demo.com");
            student.setPassword(encoder.encode("student123")); student.setRole(User.Role.student);
            userRepo.save(student);

            User employer = new User();
            employer.setName("Demo Employer"); employer.setEmail("employer@demo.com");
            employer.setPassword(encoder.encode("employer123")); employer.setRole(User.Role.employer);
            userRepo.save(employer);

            User admin = new User();
            admin.setName("Demo Admin"); admin.setEmail("admin@demo.com");
            admin.setPassword(encoder.encode("admin123")); admin.setRole(User.Role.admin);
            userRepo.save(admin);

            User officer = new User();
            officer.setName("Demo Officer"); officer.setEmail("officer@demo.com");
            officer.setPassword(encoder.encode("officer123")); officer.setRole(User.Role.officer);
            userRepo.save(officer);

            String[][] jobData = {
                {"Google", "Software Engineer", "Bangalore", "₹18-25 LPA", "Full-time"},
                {"Microsoft", "Cloud Developer", "Hyderabad", "₹15-22 LPA", "Full-time"},
                {"Amazon", "Backend Developer", "Mumbai", "₹12-18 LPA", "Full-time"},
                {"Flipkart", "Frontend Developer", "Bangalore", "₹10-15 LPA", "Full-time"},
                {"TCS", "Full Stack Developer", "Chennai", "₹6-10 LPA", "Full-time"},
                {"Infosys", "Data Analyst", "Pune", "₹5-8 LPA", "Full-time"},
            };

            for (String[] d : jobData) {
                Job job = new Job();
                job.setCompany(d[0]); job.setPosition(d[1]); job.setLocation(d[2]);
                job.setSalary(d[3]); job.setType(d[4]); job.setPosted("2 days ago");
                job.setEmployer(employer);
                jobRepo.save(job);
            }
        };
    }
}
