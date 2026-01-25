package com.nexus.evolution.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserVerificationRepository extends JpaRepository<UserVerification, Long> {

    Boolean existsByEmail(String email);

    Optional<UserVerification> findByEmail(String email);

    Optional<UserVerification> findByToken(String token);
    
    @Modifying
    @Query("DELETE FROM UserVerification uv WHERE uv.email = :email")
    void deleteByEmail(@Param("email") String email);
}

