package br.com.curriculostar.resume.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.util.Texts;

@Entity
@Table(name = "resumes")
public class Resume {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "profile_id", nullable = false, updatable = false)
	private UUID profileId;

	@Column(nullable = false)
	private String title;

	@Column(name = "full_name", nullable = false)
	private String fullName;

	private String city;

	@Column(nullable = false)
	private String email;

	private String phone;

	private String linkedin;

	private String objective;

	@JdbcTypeCode(SqlTypes.ARRAY)
	@Column(nullable = false, columnDefinition = "text[]")
	private List<String> skills = new ArrayList<>();

	@Column(name = "no_formal_experience", nullable = false)
	private boolean noFormalExperience;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Resume() {
	}

	public Resume(UUID profileId, ResumeData data) {
		this.profileId = profileId;
		this.createdAt = Instant.now();
		update(data);
	}

	public void update(ResumeData data) {
		this.title = data.title().trim();
		this.fullName = data.fullName().trim();
		this.city = Texts.textOrNull(data.city());
		this.email = data.email().trim();
		this.phone = Texts.textOrNull(data.phone());
		this.linkedin = Texts.textOrNull(data.linkedin());
		this.objective = Texts.textOrNull(data.objective());
		this.skills = new ArrayList<>(data.skills().stream().map(String::trim).toList());
		this.noFormalExperience = data.noFormalExperience();
		this.updatedAt = Instant.now();
	}

	public void markAsUpdated() {
		this.updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public ResumeData data() {
		return new ResumeData(title, fullName, city, email, phone, linkedin, objective, List.copyOf(skills),
				noFormalExperience);
	}
}
