package com.nexus.evolution.progress;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.progress.dto.CertificateResponse;
import com.nexus.evolution.progress.dto.CourseProgressResponse;
import com.nexus.evolution.progress.dto.CertificateErrorResponse;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/progress")
@Tag(name = "Progressos", description = "Endpoint para genrenciar o progresso dos alunos")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }
    
    /**
     * Progresso de um usuário em um curso específico.
     * Ex.: GET /api/v1/progress/users/42/courses/7
     */
    @GetMapping("/enrollment/{enrollmentId}")
    public ResponseEntity<CourseProgressResponse> getProgressForEnrollment(
            @PathVariable Long enrollmentId) {
        return ResponseEntity.ok(progressService.getProgressForEnrollment(enrollmentId));
    }

    // Marca a lesson como completa. Não precisa de body porque watchedSeconds foi removido.
    @PostMapping("/enrollments/{enrollmentId}/lessons/{lessonId}/complete")
    public ResponseEntity<CertificateResponse> completeLesson(
            @PathVariable Long enrollmentId,
            @PathVariable Long lessonId) {

        var cert = progressService.markLessonComplete(enrollmentId, lessonId);
        if (cert != null) {
            var resp = new CertificateResponse(cert.getId(), cert.getCode(), cert.getIssuedAt(), cert.getPdfUrl());
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } else {
            // Nenhum certificado gerado — apenas progresso parcial
            return ResponseEntity.noContent().build();
        }
    }

    @GetMapping("/enrollments/{enrollmentId}/certificate")
    public ResponseEntity<?> getCertificate(@PathVariable Long enrollmentId) {
        var opt = progressService.getCertificateForEnrollment(enrollmentId);
        if (opt.isPresent()) {
            var cert = opt.get();
            var resp = new CertificateResponse(cert.getId(), cert.getCode(), cert.getIssuedAt(), cert.getPdfUrl());
            return ResponseEntity.ok(resp);
        } else {
            // mensagem amigável quando não existe certificado
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CertificateErrorResponse("Você ainda não concluiu o curso")); // aqui vai dar essa mensagem mesmo se a pessoa não tiver matricula no curso e o curso não exitir, mas o front só vai chamar esse endpoint quando o curso existir
        }
    }
}