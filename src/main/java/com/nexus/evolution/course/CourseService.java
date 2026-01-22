package com.nexus.evolution.course;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import com.nexus.evolution.course.aggregate.ModuleLesson;
import com.nexus.evolution.course.aggregate.ModuleLessonRepository;
import com.nexus.evolution.course.aggregate.CourseModule;
import com.nexus.evolution.course.dto.CourseResponse;
import com.nexus.evolution.course.dto.CourseSummaryResponse;
import com.nexus.evolution.course.dto.CreateCourseRequest;
import com.nexus.evolution.course.dto.CreateLessonRequest;
import com.nexus.evolution.course.dto.CreateModuleRequest;
import com.nexus.evolution.course.dto.LessonResponse;
import com.nexus.evolution.course.dto.ModuleResponse;
import com.nexus.evolution.course.dto.ReorderRequest;
import com.nexus.evolution.course.dto.UpdateCourseRequest;
import com.nexus.evolution.course.dto.UpdateLessonRequest;
import com.nexus.evolution.course.dto.UpdateModuleRequest;

import jakarta.persistence.EntityManager;

@Service
public class CourseService {
	private final CourseRepository courseRepository;
	private final ModuleLessonRepository lessonRepository;
	private final EntityManager em;
	
	public CourseService(CourseRepository courseRepository, ModuleLessonRepository lessonRepository, EntityManager em) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.em = em;
    }
	
	@Transactional // tudo da certo ou NADA é gravado
    public Long createCourse(CreateCourseRequest dto, CourseCategory category) {
    	Course course = new Course();
    	course.setTitle(dto.title());
    	course.setDescription(dto.description());
    	course.setPrice(dto.price());
    	course.setCategory(category);
    	course.setStatus(CourseStatus.DRAFT);
    	return courseRepository.save(course).getId();
    }
	
	@Transactional
	public void addModule(Long courseId, CreateModuleRequest dto) {
	    Course course = findCourse(courseId);

	    CourseModule module = new CourseModule();
	    module.setTitle(dto.title());
	    module.setOrderIndex(dto.orderIndex());

	    module.setCourse(course);
	    course.getModules().add(module);
	}
	
	@Transactional
	public void addLesson(
	    Long courseId,
	    Long moduleId,
	    CreateLessonRequest dto
	) {
	    Course course = findCourse(courseId);

	    CourseModule module = course.getModules()
	        .stream()
	        .filter(m -> m.getId().equals(moduleId))
	        .findFirst()
	        .orElseThrow();

	    ModuleLesson lesson = new ModuleLesson();
	    lesson.setTitle(dto.title());
	    lesson.setVideoUrl(dto.videoUrl());
	    lesson.setOrderIndex(dto.orderIndex());
	    lesson.setDurationInSeconds(dto.duration());

	    lesson.setModule(module);
	    module.getLessons().add(lesson);
	}
	
	@Transactional(readOnly = true)
	public List<CourseSummaryResponse> findAll() {
	    return courseRepository.findAll().stream()
	        .map(c -> new CourseSummaryResponse(
	            c.getId(),
	            c.getTitle(),
	            c.getDescription(),
	            c.getPrice(),
	            c.getCategory(),
	            c.getStatus()
	        ))
	        .toList();
	}
	
	@Transactional(readOnly = true)
	public CourseResponse findById(Long id) {
	    Course course = courseRepository.findById(id)
	        .orElseThrow();

	    return mapToResponse(course);
	}
	
	@Transactional
	public void update(Long id, UpdateCourseRequest dto, CourseCategory category, CourseStatus status) {
	    Course course = courseRepository.findById(id)
	        .orElseThrow();

	    course.setTitle(dto.title());
	    course.setDescription(dto.description());
	    course.setPrice(dto.price());
	    course.setCategory(category);
	    course.setStatus(status);
	}
	
	@Transactional
	public void delete(Long id) {
	    Course course = courseRepository.findById(id)
	        .orElseThrow();

	    courseRepository.delete(course);
	}
	
	 /* ---------- Module related operations (managed through Course aggregate) ---------- */

    @Transactional
    public void updateModule(Long courseId, Long moduleId, UpdateModuleRequest dto) {
        Course course = findCourse(courseId);
        CourseModule module = course.getModules().stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Módulo não encontrado"));

        if (dto.title() != null) module.setTitle(dto.title());

        if (dto.orderIndex() != null) {
            List<CourseModule> modules = course.getModules().stream()
                    .sorted(Comparator.comparingInt(m -> m.getOrderIndex() == null ? Integer.MAX_VALUE : m.getOrderIndex()))
                    .collect(Collectors.toList());

            modules.removeIf(m -> m.getId().equals(moduleId));
            int pos = Math.max(1, dto.orderIndex());
            pos = Math.min(pos, modules.size() + 1);
            modules.add(pos - 1, module);

            int idx = 1;
            for (CourseModule m : modules) {
                m.setOrderIndex(idx++);
            }
            course.getModules().clear();
            course.getModules().addAll(modules);
        }
    }

    @Transactional
    public void deleteModule(Long courseId, Long moduleId) {
        Course course = findCourse(courseId);

        CourseModule toRemove = course.getModules().stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Módulo não encontrado"));

        // remove do agregado (orphanRemoval/cascade fará o delete)
        course.getModules().remove(toRemove);

        // cria a lista ordenada dos módulos restantes na ordem desejada
        List<CourseModule> ordered = course.getModules().stream()
                .sorted(Comparator.comparingInt(m -> m.getOrderIndex() == null ? Integer.MAX_VALUE : m.getOrderIndex()))
                .collect(Collectors.toList());

        // 1) atribui valores temporários únicos (negativos) para evitar colisões
        int tmpBase = -1_000_000;
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(tmpBase - i);
        }
        // força os updates temporários no DB agora
        em.flush();

        // 2) atribui os índices finais 1..N
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(i + 1);
        }
        em.flush();

        // 3) atualiza a coleção em memória para refletir a nova ordem (garante serialização correta)
        course.getModules().clear();
        course.getModules().addAll(ordered);
    }

    @Transactional
    public void reorderModules(Long courseId, ReorderRequest dto) {
        Course course = findCourse(courseId);

        Map<Long, CourseModule> map = course.getModules().stream()
                .collect(Collectors.toMap(CourseModule::getId, Function.identity()));

        List<CourseModule> ordered = new ArrayList<>();
        for (Long id : dto.orderedIds()) {
            CourseModule m = map.get(id);
            if (m == null) throw new RuntimeException("Módulo " + id + " não pertence ao curso");
            ordered.add(m);
        }
        for (CourseModule m : course.getModules()) {
            if (!dto.orderedIds().contains(m.getId())) ordered.add(m);
        }

        int tmpBase = -1_000_000;
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(tmpBase - i);
        }
        em.flush();

        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(i + 1);
        }
        em.flush();
    }

    /* ---------- Lesson related operations (managed through Course aggregate) ---------- */

    @Transactional
    public void updateLesson(Long courseId, Long moduleId, Long lessonId, UpdateLessonRequest dto) {
        Course course = findCourse(courseId);
        CourseModule module = course.getModules().stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Módulo não encontrado"));

        ModuleLesson lesson = module.getLessons().stream()
                .filter(l -> l.getId().equals(lessonId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Lesson não encontrada"));

        if (dto.title() != null) lesson.setTitle(dto.title());
        if (dto.videoUrl() != null) lesson.setVideoUrl(dto.videoUrl());
        if (dto.duration() != null) lesson.setDurationInSeconds(dto.duration());

        if (dto.orderIndex() != null) {
            List<ModuleLesson> lessons = module.getLessons().stream()
                    .sorted(Comparator.comparingInt(l -> l.getOrderIndex() == null ? Integer.MAX_VALUE : l.getOrderIndex()))
                    .collect(Collectors.toList());

            lessons.removeIf(l -> l.getId().equals(lessonId));
            int pos = Math.max(1, dto.orderIndex());
            pos = Math.min(pos, lessons.size() + 1);
            lessons.add(pos - 1, lesson);

            int idx = 1;
            for (ModuleLesson l : lessons) l.setOrderIndex(idx++);
            module.getLessons().clear();
            module.getLessons().addAll(lessons);
        }
    }

    @Transactional
    public void deleteLesson(Long courseId, Long moduleId, Long lessonId) {
        Course course = findCourse(courseId);

        CourseModule module = course.getModules().stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Módulo não encontrado"));

        ModuleLesson toRemove = module.getLessons().stream()
                .filter(l -> l.getId().equals(lessonId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Lesson não encontrada"));

        // remove do agregado (orphanRemoval vai deletar)
        module.getLessons().remove(toRemove);

        // ordered = restantes na ordem atual
        List<ModuleLesson> ordered = module.getLessons().stream()
                .sorted(Comparator.comparingInt(l -> l.getOrderIndex() == null ? Integer.MAX_VALUE : l.getOrderIndex()))
                .collect(Collectors.toList());

        // 1) atribui temporários
        int tmpBase = -1_000_000;
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(tmpBase - i);
        }
        em.flush();

        // 2) atribui finais
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(i + 1);
        }
        em.flush();

        // 3) atualiza a coleção em memória
        module.getLessons().clear();
        module.getLessons().addAll(ordered);
    }

    @Transactional
    public void reorderLessons(Long courseId, Long moduleId, ReorderRequest dto) {
        Course course = findCourse(courseId);
        CourseModule module = course.getModules().stream()
                .filter(m -> m.getId().equals(moduleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Módulo não encontrado"));

        // map id -> lesson e validação
        var map = module.getLessons().stream()
                .collect(Collectors.toMap(ModuleLesson::getId, Function.identity()));

        // construir a sequência desejada (items na ordem do DTO + os demais ao final)
        List<ModuleLesson> ordered = new ArrayList<>();
        for (Long id : dto.orderedIds()) {
            ModuleLesson l = map.get(id);
            if (l == null) throw new RuntimeException("Lesson " + id + " não pertence ao módulo");
            ordered.add(l);
        }
        for (ModuleLesson l : module.getLessons()) {
            if (!dto.orderedIds().contains(l.getId())) ordered.add(l);
        }

        // 1) atribuir valores temporários únicos que não conflitem com os atuais
        // usamos valores negativos grandes (ex.: -1_000_000, -1_000_001, ...)
        int tmpBase = -1_000_000;
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(tmpBase - i);
        }
        // força persistência no DB para que os valores temporários sejam gravados
        em.flush();

        // 2) agora atribui os índices finais 1..N
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setOrderIndex(i + 1);
        }
        em.flush();
    }
	
	private Course findCourse(Long courseId) {
        return courseRepository.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Curso não encontrado"));
    }
	
	private CourseResponse mapToResponse(Course course) {
	    return new CourseResponse(
	        course.getId(),
	        course.getTitle(),
	        course.getDescription(),
	        course.getPrice(),
	        course.getCategory(),
	        course.getStatus(),
	        course.getModules().stream()
	            .map(this::mapModuleToResponse)
	            .toList()
	    );
	}

	private ModuleResponse mapModuleToResponse(CourseModule module) {
	    return new ModuleResponse(
	        module.getId(),
	        module.getTitle(),
	        module.getOrderIndex(),
	        module.getLessons().stream()
	            .map(this::mapLessonToResponse)
	            .toList()
	    );
	}

	private LessonResponse mapLessonToResponse(ModuleLesson lesson) {
	    return new LessonResponse(
	        lesson.getId(),
	        lesson.getTitle(),
	        lesson.getVideoUrl(),
	        lesson.getOrderIndex(),
	        lesson.getDurationInSeconds()
	    );
	}
}
