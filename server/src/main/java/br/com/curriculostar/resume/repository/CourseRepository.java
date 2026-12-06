package br.com.curriculostar.resume.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.resume.model.Course;

public interface CourseRepository extends JpaRepository<Course, UUID> {

	List<Course> findByResumeIdOrderByPosition(UUID resumeId);
}
