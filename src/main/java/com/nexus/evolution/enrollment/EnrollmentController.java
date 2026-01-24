package com.nexus.evolution.enrollment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.course.dto.CourseSummaryResponse;
import com.nexus.evolution.enrollment.dto.CreateEnrollmentRequest;
import com.nexus.evolution.enrollment.dto.EnrollmentResponse;
import com.nexus.evolution.enrollment.dto.UpdateEnrollmentStatusRequest;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/v1/enrollments")
@Tag(name = "Matrículas", description = "Endpoint para gerenciar a matrícula dos usuários")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    
    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> enroll(@RequestBody CreateEnrollmentRequest dto) {
        Long id = enrollmentService.enrollUser(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @GetMapping("/my-courses")
    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    public ResponseEntity<List<CourseSummaryResponse>> myCourses(
        @RequestParam Long userId
    ) {
        return ResponseEntity.ok(
            enrollmentService.getUserCourses(userId)
        );
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EnrollmentResponse>> list() {
        return ResponseEntity.ok(
            enrollmentService.findAll()
        );
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EnrollmentResponse> getById(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(
            enrollmentService.findById(id)
        );
    }
    
    @PatchMapping("/{id}/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateStatus(
        @PathVariable Long id,
        @Parameter(description = "Status da matrícula", schema = @Schema(implementation = EnrollmentStatus.class))
        @PathVariable("status") EnrollmentStatus status
    ) {
        enrollmentService.updateStatus(new UpdateEnrollmentStatusRequest(id, status));
        return ResponseEntity.noContent().build();
    }
}
