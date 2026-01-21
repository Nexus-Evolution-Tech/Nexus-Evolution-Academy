package com.nexus.evolution.progress;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.course.aggregate.CourseModule;
import com.nexus.evolution.course.aggregate.ModuleLesson;
import com.nexus.evolution.course.aggregate.ModuleLessonRepository;
import com.nexus.evolution.enrollment.Enrollment;
import com.nexus.evolution.enrollment.EnrollmentRepository;
import com.nexus.evolution.enrollment.EnrollmentStatus;

@Service
public class ProgressService {

    private final EnrollmentRepository enrollmentRepository;
    private final ModuleLessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final CertificateRepository certificateRepository;

    public ProgressService(
            EnrollmentRepository enrollmentRepository,
            ModuleLessonRepository lessonRepository,
            LessonProgressRepository lessonProgressRepository,
            CertificateRepository certificateRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.lessonProgressRepository = lessonProgressRepository;
        this.certificateRepository = certificateRepository;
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

        // evita duplicidade
        if (lessonProgressRepository.existsByEnrollmentIdAndLessonId(enrollmentId, lessonId)) {
            // já completado — retorna certificado existente caso já tenha sido emitido
            return certificateRepository.findByEnrollmentId(enrollmentId).orElse(null);
        }

        LessonProgress progress = LessonProgress.builder()
                .enrollment(enrollment)
                .lesson(lesson)
                .completedAt(LocalDateTime.now())
                .build();

        lessonProgressRepository.save(progress);

        // calcula total de lessons do curso
        int totalLessons = enrollment.getCourse().getModules().stream()
                .mapToInt(m -> m.getLessons().size())
                .sum();

        long completed = lessonProgressRepository.countByEnrollmentId(enrollmentId);

        if (totalLessons > 0 && completed >= totalLessons) {
            // concluiu o curso
            enrollment.setStatus(EnrollmentStatus.FINISHED);
            enrollmentRepository.save(enrollment);

            // cria/retorna certificado
            Certificate cert = certificateRepository.findByEnrollmentId(enrollmentId)
                    .orElseGet(() -> {
                        Certificate c = Certificate.builder()
                                .enrollment(enrollment)
                                .issuedAt(LocalDateTime.now())
                                .code(UUID.randomUUID().toString())
                                .pdfUrl(null) // gerar PDF/URL externamente e atualizar se desejar
                                .build();
                        return certificateRepository.save(c);
                    });
            return cert;
        }

        return null; // ainda não concluiu — opcional: retornar progresso parcial
    }

    @Transactional(readOnly = true)
    public Optional<Certificate> getCertificateForEnrollment(Long enrollmentId) {
        return certificateRepository.findByEnrollmentId(enrollmentId);
    }
}