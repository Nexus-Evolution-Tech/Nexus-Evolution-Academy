package com.nexus.evolution.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nexus.evolution.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
	List<Enrollment> findByUserId(Long userId);
}
