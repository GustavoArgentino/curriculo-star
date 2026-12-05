package br.com.curriculostar.resume.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.curriculostar.resume.model.Experience;

public interface ExperienceRepository extends JpaRepository<Experience, UUID> {

	@Query("""
			select e from Experience e
			where e.resumeId = :resumeId
			order by case when e.endDate is null then 0 else 1 end, e.startDate desc, e.createdAt desc
			""")
	List<Experience> listMostRecentFirst(@Param("resumeId") UUID resumeId);

	Optional<Experience> findByIdAndResumeId(UUID id, UUID resumeId);
}
