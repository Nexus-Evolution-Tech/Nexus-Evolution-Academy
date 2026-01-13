package com.nexus.evolution.course;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.course.dto.CourseResponse;
import com.nexus.evolution.course.dto.CourseSummaryResponse;
import com.nexus.evolution.course.dto.CreateCourseRequest;
import com.nexus.evolution.course.dto.CreateLessonRequest;
import com.nexus.evolution.course.dto.CreateModuleRequest;
import com.nexus.evolution.course.dto.UpdateCourseRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Cursos", description = "Endpoint para gerenciar os cursos da plataforma")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    // ========================
    // CREATE
    // ========================
    @PostMapping
    public ResponseEntity<Long> create(@Valid @RequestBody CreateCourseRequest dto) {
        Long id = courseService.createCourse(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    // ========================
    // LIST ALL
    // ========================
    @GetMapping
    public List<CourseSummaryResponse> list() {
        return courseService.findAll();
    }

    // ========================
    // GET BY ID (DETAIL)
    // ========================
    @GetMapping("/{id}")
    public CourseResponse detail(@PathVariable Long id) {
        return courseService.findById(id);
    }

    // ========================
    // UPDATE
    // ========================
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseRequest dto
    ) {
        courseService.update(id, dto);
        return ResponseEntity.noContent().build();
    }

    // ========================
    // DELETE
    // ========================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ========================
    // ADD MODULE
    // ========================
    @PostMapping("/{courseId}/modules")
    public ResponseEntity<Void> addModule(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateModuleRequest dto
    ) {
        courseService.addModule(courseId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // ========================
    // ADD LESSON
    // ========================
    @PostMapping("/{courseId}/modules/{moduleId}/lessons")
    public ResponseEntity<Void> addLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @Valid @RequestBody CreateLessonRequest dto
    ) {
        courseService.addLesson(courseId, moduleId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
