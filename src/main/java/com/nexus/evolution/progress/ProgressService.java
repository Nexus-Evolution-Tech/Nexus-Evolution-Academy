package com.nexus.evolution.progress;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.course.Course;
import com.nexus.evolution.course.CourseRepository;
import com.nexus.evolution.course.aggregate.CourseModule;
import com.nexus.evolution.course.aggregate.ModuleLesson;
import com.nexus.evolution.course.aggregate.ModuleLessonRepository;
import com.nexus.evolution.enrollment.Enrollment;
import com.nexus.evolution.enrollment.EnrollmentRepository;
import com.nexus.evolution.enrollment.EnrollmentStatus;
import com.nexus.evolution.progress.dto.CourseProgressResponse;

@Service
public class ProgressService {

    private final EnrollmentRepository enrollmentRepository;
    private final ModuleLessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final CertificateRepository certificateRepository;
    private final CourseAggregatesRepository courseAggregatesRepository;
    
    public ProgressService(
            EnrollmentRepository enrollmentRepository,
            ModuleLessonRepository lessonRepository,
            LessonProgressRepository lessonProgressRepository,
            CertificateRepository certificateRepository,
            CourseAggregatesRepository courseAggregatesRepository,
            CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.certificateRepository = certificateRepository;
        this.courseAggregatesRepository = courseAggregatesRepository;
    }
    
    /**
     * Progresso por usuário + curso.
     */
    @Transactional(readOnly = true)
    public CourseProgressResponse getProgressForEnrollment(Long enrollmentId) {

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));

        Long totalLessons = courseAggregatesRepository
                .countLessonsInCourse(enrollment.getCourse().getId());

        Long completedLessons =
                lessonProgressRepository.countCompletedLessonsByEnrollment(enrollmentId);

        Long totalModules = courseAggregatesRepository
                .countModulesInCourse(enrollment.getCourse().getId());

        Long completedModules =
                lessonProgressRepository.countCompletedModulesByEnrollment(enrollmentId);

        Double percent = (totalLessons == 0)
                ? 0.0
                : completedLessons * 100.0 / totalLessons;

        Boolean courseDone = totalLessons > 0 && completedLessons >= totalLessons;

        return new CourseProgressResponse(
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitle(),
                totalLessons.intValue(),
                completedLessons.intValue(),
                totalModules.intValue(),
                completedModules.intValue(),
                Math.round(percent * 100.0) / 100.0,
                courseDone
        );
    }

    @Transactional
    public Certificate markLessonComplete(Long enrollmentId, Long lessonId) {

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found"));

        ModuleLesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));

        // valida se a lesson pertence ao mesmo curso da matrícula
        Long courseIdOfLesson = lesson.getModule().getCourse().getId();
        if (!enrollment.getCourse().getId().equals(courseIdOfLesson)) {
            throw new IllegalArgumentException("Lesson does not belong to the enrolled course");
        }

        // evita duplicidade POR MATRÍCULA (CORRETO)
        if (lessonProgressRepository.existsByEnrollmentIdAndLessonId(enrollmentId, lessonId)) {
            return certificateRepository.findByEnrollmentId(enrollmentId).orElse(null);
        }

        LessonProgress progress = LessonProgress.builder()
                .enrollment(enrollment)
                .lesson(lesson)
                .completed(true)
                .completedAt(Instant.now())
                .build();

        lessonProgressRepository.save(progress);

        // calcula total de lessons do curso
        int totalLessons = enrollment.getCourse().getModules().stream()
                .mapToInt(m -> m.getLessons().size())
                .sum();

        long completed = lessonProgressRepository.countByEnrollmentId(enrollmentId);

        if (totalLessons > 0 && completed >= totalLessons) {
            enrollment.setStatus(EnrollmentStatus.FINISHED);
            enrollmentRepository.save(enrollment);

            return certificateRepository.findByEnrollmentId(enrollmentId)
                    .orElseGet(() -> certificateRepository.save(
                            Certificate.builder()
                                    .enrollment(enrollment)
                                    .issuedAt(LocalDateTime.now())
                                    .code(UUID.randomUUID().toString())
                                    .pdfUrl(null)
                                    .build()
                    ));
        }

        return null;
    }

    @Transactional(readOnly = true)
    public Optional<Certificate> getCertificateForEnrollment(Long enrollmentId) {
        return certificateRepository.findByEnrollmentId(enrollmentId);
    }
}