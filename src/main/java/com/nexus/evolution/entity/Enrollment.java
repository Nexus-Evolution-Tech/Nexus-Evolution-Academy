package com.nexus.evolution.entity;

import java.time.LocalDateTime;

import com.nexus.evolution.model.EnrollmentStatus;
import com.nexus.evolution.entity.Course;
import com.nexus.evolution.entity.User;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Course course;

    private LocalDateTime purchaseDate;
    
    private EnrollmentStatus status;
}