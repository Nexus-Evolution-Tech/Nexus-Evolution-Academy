package com.nexus.evolution.course;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.chat.ChatMessage;
import com.nexus.evolution.chat.CourseChatService;
import com.nexus.evolution.chat.dto.ChatMessageResponse;
import com.nexus.evolution.chat.dto.ChatResponse;
import com.nexus.evolution.chat.dto.SendMessageRequest;
import com.nexus.evolution.course.dto.CourseResponse;
import com.nexus.evolution.course.dto.CourseSummaryResponse;
import com.nexus.evolution.course.dto.CreateCourseRequest;
import com.nexus.evolution.course.dto.CreateLessonRequest;
import com.nexus.evolution.course.dto.CreateModuleRequest;
import com.nexus.evolution.course.dto.ReorderRequest;
import com.nexus.evolution.course.dto.UpdateCourseRequest;
import com.nexus.evolution.course.dto.UpdateLessonRequest;
import com.nexus.evolution.course.dto.UpdateModuleRequest;
import com.nexus.evolution.user.Role;

import java.nio.file.attribute.UserPrincipal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Cursos", description = "Endpoint para gerenciar os cursos da plataforma")
public class CourseController {

    private final CourseService courseService;
    private final CourseChatService chatService;

    public CourseController(CourseService courseService, CourseChatService chatService) {
        this.courseService = courseService;
        this.chatService = chatService;
    }
    
    @PostMapping("/category/{category}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> create(
    		@Parameter(description = "Categoria do curso", schema = @Schema(implementation = CourseCategory.class))
            @PathVariable("category") CourseCategory category,
    		@Valid @RequestBody CreateCourseRequest dto
    ) {
        Long id = courseService.createCourse(dto, category);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @GetMapping
    public ResponseEntity<List<CourseSummaryResponse>> list() {
        return ResponseEntity.ok(courseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> detail(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.findById(id));
    }
    
    @PatchMapping("/{id}/category/{category}/status/{status}") // parcial update: null não é atualizado
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @Parameter(description = "Categoria do curso", schema = @Schema(implementation = CourseCategory.class))
            @PathVariable("category") CourseCategory category,
            @Parameter(description = "Status do curso", schema = @Schema(implementation = CourseStatus.class))
            @PathVariable("status") CourseStatus status,
            @Valid @RequestBody UpdateCourseRequest dto
    ) {
        courseService.update(id, dto, category, status);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    //Modules
    @PatchMapping("/{courseId}/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> updateModule(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @RequestBody UpdateModuleRequest dto) {
        courseService.updateModule(courseId, moduleId, dto);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{courseId}/modules/{moduleId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteModule(
            @PathVariable Long courseId,
            @PathVariable Long moduleId) {
        courseService.deleteModule(courseId, moduleId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{courseId}/modules/reorder")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> reorderModules(
            @PathVariable Long courseId,
            @RequestBody ReorderRequest dto) {
        courseService.reorderModules(courseId, dto);
        return ResponseEntity.ok().build();
    }

    // Lessons
    @PatchMapping("/{courseId}/modules/{moduleId}/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> updateLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lessonId,
            @RequestBody UpdateLessonRequest dto) {
        courseService.updateLesson(courseId, moduleId, lessonId, dto);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{courseId}/modules/{moduleId}/lessons/{lessonId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @PathVariable Long lessonId) {
        courseService.deleteLesson(courseId, moduleId, lessonId);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{courseId}/modules/{moduleId}/lessons/reorder")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> reorderLessons(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @RequestBody ReorderRequest dto) {
        courseService.reorderLessons(courseId, moduleId, dto);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{courseId}/modules")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> addModule(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateModuleRequest dto
    ) {
        courseService.addModule(courseId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
    @PostMapping("/{courseId}/modules/{moduleId}/lessons")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> addLesson(
            @PathVariable Long courseId,
            @PathVariable Long moduleId,
            @Valid @RequestBody CreateLessonRequest dto
    ) {
        courseService.addLesson(courseId, moduleId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
    @GetMapping("/{courseId}/chat")
    public ChatResponse getChat(
            @PathVariable Long courseId,
            @RequestParam("userId") Long userId // ou do JWT
    ) {
        return chatService.getChat(userId, courseId);
    }
    
    @PostMapping("/{courseId}/chat/messages")
    public ChatMessageResponse sendMessage(
            @PathVariable Long courseId,
            @RequestParam Long userId,
            @RequestBody SendMessageRequest request) {

        ChatMessage msg =
            chatService.sendMessage(userId, courseId, request.message());

        return ChatMessageResponse.from(msg);
    }
}
