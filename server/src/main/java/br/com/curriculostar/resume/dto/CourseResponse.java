package br.com.curriculostar.resume.dto;

import java.util.UUID;

import br.com.curriculostar.resume.model.Course;

public record CourseResponse(UUID id, CourseData data) {

	public static CourseResponse from(Course course) {
		return new CourseResponse(course.getId(), course.data());
	}
}
