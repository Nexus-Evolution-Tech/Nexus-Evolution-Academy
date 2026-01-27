package com.nexus.evolution.user;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
	public Optional<User> findByEmail(String email);
	Boolean existsByEmail(String email);
	Boolean existsByRole(Role role);
	public Optional<User> findByIdAndActiveTrue(Long id);
	List<User> findAllByActiveTrue();
}
