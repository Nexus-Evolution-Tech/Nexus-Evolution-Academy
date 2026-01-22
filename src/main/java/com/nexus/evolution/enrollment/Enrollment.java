package com.nexus.evolution.enrollment;

import java.time.LocalDateTime;

import com.nexus.evolution.course.Course;
import com.nexus.evolution.user.User;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table( //um usuario so pode matricular uma vez em um determinado curso
  uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "course_id"})
  }
)
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Course course;

    private LocalDateTime enrolledAt;
    
    @Enumerated(EnumType.STRING) //sem isso o JPA salva em ordinal -> bomba-relogio
    private EnrollmentStatus status;
}