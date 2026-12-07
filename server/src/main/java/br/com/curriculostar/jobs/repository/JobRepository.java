package br.com.curriculostar.jobs.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.curriculostar.jobs.model.JobPosting;

public interface JobRepository extends JpaRepository<JobPosting, UUID> {

	List<JobPosting> findBySourceAndExternalIdIn(String source, Collection<String> externalIds);

	List<JobPosting> findByOrderByUpdatedAtDesc(Limit limit);

	@Modifying
	@Query(value = """
			insert into saved_jobs (profile_id, job_id) values (:profileId, :jobId)
			on conflict (profile_id, job_id) do nothing
			""", nativeQuery = true)
	void save(@Param("profileId") UUID profileId, @Param("jobId") UUID jobId);

	@Modifying
	@Query(value = "delete from saved_jobs where profile_id = :profileId and job_id = :jobId", nativeQuery = true)
	void removeSaved(@Param("profileId") UUID profileId, @Param("jobId") UUID jobId);

	@Query(value = """
			select v.* from jobs v
			join saved_jobs s on s.job_id = v.id
			where s.profile_id = :profileId
			order by s.saved_at desc
			""", nativeQuery = true)
	List<JobPosting> savedBy(@Param("profileId") UUID profileId);

	@Query(value = """
			select exists (select 1 from saved_jobs where profile_id = :profileId and job_id = :jobId)
			""", nativeQuery = true)
	boolean isSaved(@Param("profileId") UUID profileId, @Param("jobId") UUID jobId);

	@Query(value = "select job_id from saved_jobs where profile_id = :profileId and job_id in (:jobIds)",
			nativeQuery = true)
	List<UUID> savedIds(@Param("profileId") UUID profileId, @Param("jobIds") Collection<UUID> jobIds);
}
