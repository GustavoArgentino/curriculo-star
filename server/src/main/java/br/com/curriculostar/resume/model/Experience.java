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

import br.com.curriculostar.resume.dto.ExperienceData;
import br.com.curriculostar.resume.util.Texts;

@Entity
@Table(name = "experiences")
public class Experience {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "resume_id", nullable = false, updatable = false)
	private UUID resumeId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ExperienceType type;

	@Column(nullable = false)
	private String organization;

	private String role;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	private String situation;

	private String task;

	private String action;

	private String result;

	@Column(nullable = false)
	private int position;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Experience() {
	}

	public Experience(UUID resumeId, ExperienceData data, int position) {
		this.resumeId = resumeId;
		this.createdAt = Instant.now();
		update(data, position);
	}

	public Experience copyFor(UUID otherResumeId) {
		Experience copy = new Experience(otherResumeId, data(), position);
		copy.createdAt = createdAt;
		return copy;
	}

	public void update(ExperienceData data, int position) {
		this.position = position;
		this.type = data.type();
		this.organization = data.organization().trim();
		this.role = Texts.textOrNull(data.role());
		this.startDate = data.startDate();
		this.endDate = data.endDate();
		this.situation = Texts.textOrNull(data.situation());
		this.task = Texts.textOrNull(data.task());
		this.action = Texts.textOrNull(data.action());
		this.result = Texts.textOrNull(data.result());
		this.updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public ExperienceData data() {
		return new ExperienceData(type, organization, role, startDate, endDate, situation, task, action, result);
	}
}
