package com.nexus.evolution.progress;

import java.time.LocalDateTime;

import com.nexus.evolution.enrollment.Enrollment;
import com.nexus.evolution.course.aggregate.ModuleLesson;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lesson_progress",
uniqueConstraints = {
    @UniqueConstraint(columnNames = {"enrollment_id", "lesson_id"})
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LessonProgress {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private Enrollment enrollment;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "lesson_id")
	private ModuleLesson lesson;

	private LocalDateTime completedAt;
}
