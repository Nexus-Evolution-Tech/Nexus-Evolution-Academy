package com.nexus.evolution.chat;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseChatRepository extends JpaRepository<CourseChat, Long> {
    Optional<CourseChat> findByUserIdAndCourseId(Long userId, Long courseId);
}

