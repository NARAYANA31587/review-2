package com.placement.repository;

import com.placement.model.Application;
import com.placement.model.User;
import com.placement.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudent(User student);
    List<Application> findByJobIn(List<Job> jobs);
    long countByStatus(String status);
}
