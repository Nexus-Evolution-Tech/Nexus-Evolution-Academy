package com.nexus.evolution.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import com.nexus.evolution.entity.Course;
import com.nexus.evolution.repository.CourseRepository;

@Service
public class CourseService {
	private final CourseRepository courseRepository;
	
	public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course create(Course course) {
        return courseRepository.save(course);
    }
    
    public Optional<Course> findById(@PathVariable Long id){
    	return courseRepository.findById(id);
    }
    
    public Course update(Course course) {
    	return courseRepository.save(course);
    }
    
    public void delete(@PathVariable Long id) {
    	courseRepository.deleteById(id);
    }
}
