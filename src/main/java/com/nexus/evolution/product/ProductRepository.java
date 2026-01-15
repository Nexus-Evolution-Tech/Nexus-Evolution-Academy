package com.nexus.evolution.product;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
	public Optional<Product> findById(Long id);
}
