package com.placement.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "jobs")
@Data
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String company;
    private String position;
    private String location;
    private String salary;
    private String type;
    private String posted;
    private int applicants = 0;

    @ManyToOne
    @JoinColumn(name = "employer_id")
    private User employer;
}
