package com.nexus.evolution.course;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface CourseRepository extends JpaRepository<Course, Long>{
	public Optional<Course> findById(Long id);
}
