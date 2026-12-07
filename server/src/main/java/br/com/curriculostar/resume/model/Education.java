package br.com.curriculostar.resume.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import br.com.curriculostar.resume.dto.EducationData;

@Entity
@Table(name = "educations")
public class Education implements ResumeItem<EducationData> {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "resume_id", nullable = false, updatable = false)
	private UUID resumeId;

	@Column(nullable = false)
	private String institution;

	@Column(nullable = false)
	private String course;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EducationLevel level;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(nullable = false)
	private int position;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Education() {
	}

	public Education(UUID resumeId, EducationData data, int position) {
		this.resumeId = resumeId;
		this.createdAt = Instant.now();
		update(data, position);
	}

	public Education copyFor(UUID otherResumeId) {
		Education copy = new Education(otherResumeId, data(), position);
		copy.createdAt = createdAt;
		return copy;
	}

	@Override
	public void update(EducationData data, int position) {
		this.position = position;
		this.institution = data.institution().trim();
		this.course = data.course().trim();
		this.level = data.level();
		this.startDate = data.startDate();
		this.endDate = data.endDate();
		this.updatedAt = Instant.now();
	}

	@Override
	public UUID getId() {
		return id;
	}

	public EducationData data() {
		return new EducationData(institution, course, level, startDate, endDate);
	}
}
