package br.com.curriculostar.resume.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import br.com.curriculostar.resume.dto.CourseData;

@Entity
@Table(name = "courses")
public class Course implements ResumeItem<CourseData> {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "resume_id", nullable = false, updatable = false)
	private UUID resumeId;

	@Column(nullable = false)
	private String name;

	private String institution;

	private Integer year;

	private Integer hours;

	@Column(nullable = false)
	private int position;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Course() {
	}

	public Course(UUID resumeId, CourseData data, int position) {
		this.resumeId = resumeId;
		this.createdAt = Instant.now();
		update(data, position);
	}

	public Course copyFor(UUID otherResumeId) {
		Course copy = new Course(otherResumeId, data(), position);
		copy.createdAt = createdAt;
		return copy;
	}

	@Override
	public void update(CourseData data, int position) {
		this.position = position;
		this.name = data.name().trim();
		this.institution = data.institution() == null || data.institution().isBlank() ? null : data.institution().trim();
		this.year = data.year();
		this.hours = data.hours();
		this.updatedAt = Instant.now();
	}

	@Override
	public UUID getId() {
		return id;
	}

	public CourseData data() {
		return new CourseData(name, institution, year, hours);
	}
}
