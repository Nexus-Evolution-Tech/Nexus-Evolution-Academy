package com.nexus.evolution.infrastructure.ai;

import com.nexus.evolution.chat.CourseChat;
import com.nexus.evolution.course.Course;

public interface CourseAIRepository {

//    String askCourseAssistant(Course course, CourseChat chat, String userMessage);

	String askCourseAssistant(Course course, String prompt);
}

