package com.nexus.evolution.service;

import com.nexus.evolution.entity.Enrollment;
import com.nexus.evolution.model.EnrollmentStatus;
import com.nexus.evolution.entity.Course;
import com.nexus.evolution.repository.EnrollmentRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public Enrollment enrollUser(Enrollment enrollment) {
        enrollment.setPurchaseDate(java.time.LocalDateTime.now());
        return enrollmentRepository.save(enrollment);
    }

    public List<Course> getUserCourses(Long userId) {
        return enrollmentRepository.findByUserId(userId)
                                   .stream()
                                   .map(Enrollment::getCourse)
                                   .collect(Collectors.toList());
    }
    
    public List<Enrollment> findAll(){
    	return enrollmentRepository.findAll();
    }
    
    public Optional<Enrollment> findById(@PathVariable Long id){
    	return enrollmentRepository.findById(id);
    }
    
    @Transactional
    public Enrollment updateStatus(Long id, EnrollmentStatus status) {
        Enrollment enrollment = enrollmentRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Enrollment not found"));

        enrollment.setStatus(status);

        return enrollment;
    }

}
