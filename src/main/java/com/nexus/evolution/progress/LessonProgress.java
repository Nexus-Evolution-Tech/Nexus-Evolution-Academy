package com.nexus.evolution.progress;

import java.time.Instant;

import jakarta.persistence.*;

import com.nexus.evolution.course.aggregate.ModuleLesson;
import com.nexus.evolution.enrollment.Enrollment;

import lombok.*;

@Entity
@Table(name = "lesson_progress", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "lesson_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
	private Enrollment enrollment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lesson_id")
    private ModuleLesson lesson;

    private Boolean completed; // true se concluída

    private Instant completedAt;
}