package com.nexus.evolution.course;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;

import com.nexus.evolution.course.aggregate.ModuleLesson;
import com.nexus.evolution.course.aggregate.CourseModule;
import com.nexus.evolution.course.dto.CourseResponse;
import com.nexus.evolution.course.dto.CourseSummaryResponse;
import com.nexus.evolution.course.dto.CreateCourseRequest;
import com.nexus.evolution.course.dto.CreateLessonRequest;
import com.nexus.evolution.course.dto.CreateModuleRequest;
import com.nexus.evolution.course.dto.LessonResponse;
import com.nexus.evolution.course.dto.ModuleResponse;
import com.nexus.evolution.course.dto.UpdateCourseRequest;

@Service
public class CourseService {
	private final CourseRepository courseRepository;
	
	public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }
	
	@Transactional // tudo da certo ou NADA é gravado
    public Long createCourse(CreateCourseRequest dto) {
    	Course course = new Course();
    	course.setTitle(dto.title());
    	course.setDescription(dto.description());
    	if (dto.price() >= 0) course.setPrice(dto.price());
    	else course.setPrice((Double) 0.0);
    	course.setCategory(dto.category());
    	course.setStatus(CourseStatus.DRAFT);
    	return courseRepository.save(course).getId();
    }
	
	@Transactional
	public void addModule(Long courseId, CreateModuleRequest dto) {
	    Course course = findCourse(courseId);

	    CourseModule module = new CourseModule();
	    module.setTitle(dto.title());
	    module.setOrderIndex(dto.order());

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
	    lesson.setOrderIndex(dto.order());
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
	public void update(Long id, UpdateCourseRequest dto) {
	    Course course = courseRepository.findById(id)
	        .orElseThrow();

	    course.setTitle(dto.title());
	    course.setDescription(dto.description());

	    if (dto.status() != null) {
	        course.setStatus(dto.status());
	    }
	}
	
	@Transactional
	public void delete(Long id) {
	    Course course = courseRepository.findById(id)
	        .orElseThrow();

	    courseRepository.delete(course);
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
