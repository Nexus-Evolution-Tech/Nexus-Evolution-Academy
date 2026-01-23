package com.nexus.evolution.enrollment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.course.Course;
import com.nexus.evolution.course.CourseRepository;
import com.nexus.evolution.course.dto.CourseSummaryResponse;
import com.nexus.evolution.enrollment.dto.CreateEnrollmentRequest;
import com.nexus.evolution.enrollment.dto.EnrollmentResponse;
import com.nexus.evolution.enrollment.dto.UpdateEnrollmentStatusRequest;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;
import com.nexus.evolution.user.UserRepository;

@Service
public class EnrollmentService {
	private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, UserRepository userRepository, CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }
    
    @Transactional
    public Long enrollUser(CreateEnrollmentRequest dto) {
        Enrollment enrollment = new Enrollment();
        enrollment.setUser(userRepository.findById(dto.userId()).orElseThrow());
        enrollment.setCourse(courseRepository.findById(dto.courseId()).orElseThrow());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(java.time.LocalDateTime.now());
        return enrollmentRepository.save(enrollment).getId();
    }
    
    @Transactional(readOnly = true)
    public EnrollmentResponse findById(Long id){
    	Enrollment enrollment = findEnrollment(id);
    	return mapToResponse(enrollment);
    }
    
    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findAll(){
    	return enrollmentRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getUserCourses(Long userId) {
        return enrollmentRepository.findByUserId(userId)
            .stream()
            .map(enrollment -> {
                Course course = enrollment.getCourse();
                return new CourseSummaryResponse(
                    course.getId(),
                    course.getTitle(),
                    course.getDescription(),
                    course.getPrice(),
                    course.getCategory(),
                    course.getStatus()
                );
            })
            .toList();
    }
    
    @Transactional
    public void updateStatus(UpdateEnrollmentStatusRequest dto) {
        Enrollment enrollment = findEnrollment(dto.enrollmentId());

        enrollment.setStatus(dto.status());
    }
    
    private EnrollmentResponse mapToResponse(Enrollment enrollment) {
    	return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getUser().getId(),
                enrollment.getCourse().getId(),
                enrollment.getStatus(),
                enrollment.getEnrolledAt()
            );
    }
    
    private Enrollment findEnrollment(Long id) {
    	return enrollmentRepository.findById(id)
        	.orElseThrow(() -> new ResourceNotFoundException("Matrícula", id));
    }
}
