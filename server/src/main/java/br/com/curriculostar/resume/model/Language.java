package br.com.curriculostar.resume.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import br.com.curriculostar.resume.dto.LanguageData;

@Entity
@Table(name = "languages")
public class Language implements ResumeItem<LanguageData> {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "resume_id", nullable = false, updatable = false)
	private UUID resumeId;

	@Column(nullable = false)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private LanguageLevel level;

	@Column(nullable = false)
	private int position;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Language() {
	}

	public Language(UUID resumeId, LanguageData data, int position) {
		this.resumeId = resumeId;
		this.createdAt = Instant.now();
		update(data, position);
	}

	public Language copyFor(UUID otherResumeId) {
		Language copy = new Language(otherResumeId, data(), position);
		copy.createdAt = createdAt;
		return copy;
	}

	@Override
	public void update(LanguageData data, int position) {
		this.position = position;
		this.name = data.name().trim();
		this.level = data.level();
		this.updatedAt = Instant.now();
	}

	@Override
	public UUID getId() {
		return id;
	}

	public LanguageData data() {
		return new LanguageData(name, level);
	}
}
