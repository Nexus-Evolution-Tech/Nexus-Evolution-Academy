package com.nexus.evolution.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.entity.Course;
import com.nexus.evolution.entity.Enrollment;
import com.nexus.evolution.model.EnrollmentStatus;
import com.nexus.evolution.service.EnrollmentService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/enrollments")
@Tag(name = "Matrículas", description = "Endpoint para gerenciar a matrícula dos usuários")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public Enrollment enroll(@RequestBody Enrollment enrollment) {
        return enrollmentService.enrollUser(enrollment);
    }

    @GetMapping("/my-courses")
    public List<Course> myCourses(@RequestParam Long userId) {
        return enrollmentService.getUserCourses(userId);
    }
    
    @GetMapping
    public List<Enrollment> list(){
    	return enrollmentService.findAll();
    }
    
    @GetMapping("/{id}")
    public Optional<Enrollment> getById(Long id){
    	return enrollmentService.findById(id);
    }
    
    @PutMapping("/change-status")
    public Enrollment update(@PathVariable Long id, @RequestParam EnrollmentStatus enrollmentStatus) {
    	return enrollmentService.updateStatus(id, enrollmentStatus);
    }
}

