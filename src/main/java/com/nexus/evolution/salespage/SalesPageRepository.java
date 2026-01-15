package com.nexus.evolution.salespage;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesPageRepository extends JpaRepository<SalesPage, Long> {
    Optional<SalesPage> findBySlugAndActiveTrue(String slug);
}

