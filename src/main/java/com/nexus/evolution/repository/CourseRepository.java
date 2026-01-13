package com.nexus.evolution.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nexus.evolution.entity.Course;
import java.util.List;
import java.util.Optional;


public interface CourseRepository extends JpaRepository<Course, Long>{
	public Optional<Course> findById(Long id);
}
