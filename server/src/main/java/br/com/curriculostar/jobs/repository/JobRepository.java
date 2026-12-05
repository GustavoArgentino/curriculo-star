package br.com.curriculostar.jobs.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.curriculostar.jobs.model.JobPosting;

public interface JobRepository extends JpaRepository<JobPosting, UUID> {

	List<JobPosting> findBySourceAndExternalIdIn(String source, Collection<String> externalIds);

	@Query("""
			select v from JobPosting v
			where lower(concat(v.title, ' ', coalesce(v.summary, ''))) like concat('%', :keyword, '%')
			and lower(coalesce(v.city, '')) like concat('%', :city, '%')
			order by v.publishedAt desc nulls last
			""")
	List<JobPosting> findStored(@Param("keyword") String keyword, @Param("city") String city,
			Limit limit);
}
