package br.com.curriculostar.ai;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AnalysisRepository extends JpaRepository<Analysis, UUID> {

	Optional<Analysis> findByIdAndProfileId(UUID id, UUID profileId);

	Optional<Analysis> findFirstByTypeAndExperienceIdAndStatusIn(AnalysisType type, UUID experienceId,
			Collection<AnalysisStatus> status);

	Optional<Analysis> findFirstByTypeAndResumeIdAndStatusIn(AnalysisType type, UUID resumeId,
			Collection<AnalysisStatus> status);

	Optional<Analysis> findFirstByProfileIdAndResumeIdAndTypeAndStatusOrderByCompletedAtDesc(UUID profileId,
			UUID resumeId, AnalysisType type, AnalysisStatus status);

	@Modifying
	@Query("""
			update Analysis a set a.status = br.com.curriculostar.ai.AnalysisStatus.ERROR, a.error = :message,
			a.completedAt = current_timestamp
			where a.status in (br.com.curriculostar.ai.AnalysisStatus.PENDING, br.com.curriculostar.ai.AnalysisStatus.PROCESSING)
			""")
	int markInterruptedAsError(@Param("message") String message);
}
