package br.com.curriculostar.jobs.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.curriculostar.jobs.model.JobPosting;

public interface JobRepository extends JpaRepository<JobPosting, UUID> {

	List<JobPosting> findBySourceAndExternalIdIn(String source, Collection<String> externalIds);

	List<JobPosting> findByOrderByUpdatedAtDesc(Limit limit);
}
