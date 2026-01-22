package com.nexus.evolution.salespage;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesPageRepository extends JpaRepository<SalesPage, Long> {
	List<SalesPage> findAll();
    Optional<SalesPage> findById(Long id);
	Optional<SalesPage> findBySlugAndActiveTrue(String slug);
}

