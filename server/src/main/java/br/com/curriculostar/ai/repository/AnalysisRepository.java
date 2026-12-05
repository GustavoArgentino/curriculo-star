package br.com.curriculostar.ai.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.curriculostar.ai.model.Analysis;
import br.com.curriculostar.ai.model.AnalysisStatus;
import br.com.curriculostar.ai.model.AnalysisType;

public interface AnalysisRepository extends JpaRepository<Analysis, UUID> {

	Optional<Analysis> findByIdAndProfileId(UUID id, UUID profileId);

	Optional<Analysis> findFirstByTypeAndExperienceIdAndStatusIn(AnalysisType type, UUID experienceId,
			Collection<AnalysisStatus> status);

	Optional<Analysis> findFirstByTypeAndResumeIdAndStatusIn(AnalysisType type, UUID resumeId,
			Collection<AnalysisStatus> status);

	Optional<Analysis> findFirstByProfileIdAndResumeIdAndTypeAndStatusOrderByCompletedAtDesc(UUID profileId,
			UUID resumeId, AnalysisType type, AnalysisStatus status);

	Optional<Analysis> findFirstByTypeAndResumeIdAndJobIdAndStatusIn(AnalysisType type, UUID resumeId,
			UUID jobId, Collection<AnalysisStatus> status);

	Optional<Analysis> findFirstByProfileIdAndResumeIdAndJobIdAndTypeAndStatusOrderByCompletedAtDesc(
			UUID profileId, UUID resumeId, UUID jobId, AnalysisType type, AnalysisStatus status);

	List<Analysis> findByProfileIdAndResumeIdAndTypeAndStatusAndJobIdInOrderByCompletedAtDesc(UUID profileId,
			UUID resumeId, AnalysisType type, AnalysisStatus status, Collection<UUID> jobIds);

	@Modifying
	@Query("""
			update Analysis a set a.status = br.com.curriculostar.ai.model.AnalysisStatus.ERROR, a.error = :message,
			a.completedAt = current_timestamp
			where a.status in (br.com.curriculostar.ai.model.AnalysisStatus.PENDING, br.com.curriculostar.ai.model.AnalysisStatus.PROCESSING)
			""")
	int markInterruptedAsError(@Param("message") String message);
}
