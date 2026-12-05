package br.com.curriculostar.ai.model;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "analyses")
public class Analysis {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "profile_id", nullable = false, updatable = false)
	private UUID profileId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false)
	private AnalysisType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AnalysisStatus status;

	@Column(name = "resume_id", updatable = false)
	private UUID resumeId;

	@Column(name = "experience_id", updatable = false)
	private UUID experienceId;

	@Column(name = "job_id", updatable = false)
	private UUID jobId;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(columnDefinition = "jsonb")
	private String result;

	private String error;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "completed_at")
	private Instant completedAt;

	protected Analysis() {
	}

	private Analysis(UUID profileId, AnalysisType type, UUID resumeId, UUID experienceId, UUID jobId) {
		this.profileId = profileId;
		this.type = type;
		this.resumeId = resumeId;
		this.experienceId = experienceId;
		this.jobId = jobId;
		this.status = AnalysisStatus.PENDING;
		this.createdAt = Instant.now();
	}

	public static Analysis starImprovement(UUID profileId, UUID resumeId, UUID experienceId) {
		return new Analysis(profileId, AnalysisType.STAR_IMPROVEMENT, resumeId, experienceId, null);
	}

	public static Analysis resumeScore(UUID profileId, UUID resumeId) {
		return new Analysis(profileId, AnalysisType.RESUME_SCORE, resumeId, null, null);
	}

	public static Analysis compatibility(UUID profileId, UUID resumeId, UUID jobId) {
		return new Analysis(profileId, AnalysisType.COMPATIBILITY, resumeId, null, jobId);
	}

	public boolean start() {
		if (status != AnalysisStatus.PENDING) {
			return false;
		}
		this.status = AnalysisStatus.PROCESSING;
		return true;
	}

	public boolean finished() {
		return status == AnalysisStatus.COMPLETED || status == AnalysisStatus.ERROR;
	}

	public boolean processing() {
		return status == AnalysisStatus.PROCESSING;
	}

	public void complete(String resultAsJson) {
		this.status = AnalysisStatus.COMPLETED;
		this.result = resultAsJson;
		this.completedAt = Instant.now();
	}

	public void fail(String message) {
		this.status = AnalysisStatus.ERROR;
		this.error = message;
		this.completedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public AnalysisType getType() {
		return type;
	}

	public AnalysisStatus getStatus() {
		return status;
	}

	public UUID getResumeId() {
		return resumeId;
	}

	public UUID getExperienceId() {
		return experienceId;
	}

	public UUID getJobId() {
		return jobId;
	}

	public String getResult() {
		return result;
	}

	public String getError() {
		return error;
	}
}
