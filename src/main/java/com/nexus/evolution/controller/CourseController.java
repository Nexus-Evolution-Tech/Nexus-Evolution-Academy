package com.nexus.evolution.controller;

import com.nexus.evolution.entity.Course;
import com.nexus.evolution.service.CourseService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/courses")
@Tag(name = "Cursos", description = "Endpoint para gerenciar os cursos da plataforma")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<Course> list() {
        return courseService.findAll();
    }

    @PostMapping
    public Course create(@RequestBody Course course) {
        return courseService.create(course);
    }
    
    @GetMapping("/{id}")
    public Optional<Course> getById(Long id){
    	return courseService.findById(id);
    }
    
    @PutMapping
    public Course update(Course course) {
    	return courseService.update(course);
    }
    
    @DeleteMapping
    public void delete(Long id) {
    	courseService.delete(id);
    }
}
