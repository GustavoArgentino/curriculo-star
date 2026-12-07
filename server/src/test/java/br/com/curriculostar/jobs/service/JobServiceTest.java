package br.com.curriculostar.jobs.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.assertj.core.groups.Tuple;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Limit;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import br.com.curriculostar.core.exception.ResourceNotFoundException;
import br.com.curriculostar.jobs.client.JobSource;
import br.com.curriculostar.jobs.dto.ExternalJob;
import br.com.curriculostar.jobs.dto.JobResponse;
import br.com.curriculostar.jobs.dto.JobSearchResponse;
import br.com.curriculostar.jobs.exception.JobSourceUnavailableException;
import br.com.curriculostar.jobs.model.JobPosting;
import br.com.curriculostar.jobs.repository.JobRepository;

class JobServiceTest {

	private final UUID profile = UUID.randomUUID();
	private final JobSource source = mock(JobSource.class);
	private final JobRepository repository = mock(JobRepository.class);
	private final TransactionTemplate transaction = mock(TransactionTemplate.class);
	private final JobService service = new JobService(source, repository, transaction);

	@BeforeEach
	void runsTheTransactionImmediately() {
		when(transaction.execute(any())).thenAnswer(call -> {
			TransactionCallback<?> callback = call.getArgument(0);
			return callback.doInTransaction(null);
		});
	}

	@Test
	void savingANonexistentJobResponds404() {
		UUID id = UUID.randomUUID();
		when(repository.existsById(id)).thenReturn(false);

		assertThatThrownBy(() -> service.save(profile, id)).isInstanceOf(ResourceNotFoundException.class);
		verify(repository, never()).save(any(), any());
	}

	@Test
	void savingAnExistingJobStoresItForTheProfile() {
		UUID id = UUID.randomUUID();
		when(repository.existsById(id)).thenReturn(true);

		service.save(profile, id);

		verify(repository).save(profile, id);
	}

	@Test
	void searchMarksTheProfileSavedJobs() {
		JobPosting saved = job("1", "Estágio em TI");
		JobPosting another = job("2", "Auxiliar");
		List<ExternalJob> external = List.of(external("1", "Estágio em TI"), external("2", "Auxiliar"));
		when(source.search(anyString())).thenReturn(external);
		when(repository.findBySourceAndExternalIdIn(anyString(), anyCollection())).thenReturn(List.of(saved, another));
		when(repository.saveAllAndFlush(any())).thenReturn(List.of(saved, another));
		when(repository.savedIds(eq(profile), anyCollection())).thenReturn(List.of(saved.getId()));

		JobSearchResponse response = service.search(profile, "ti", "");

		assertThat(response.jobs()).extracting(JobResponse::title, JobResponse::saved)
				.containsExactly(Tuple.tuple("Estágio em TI", true), Tuple.tuple("Auxiliar", false));
	}

	@Test
	void searchSendsTheKeywordAndTheCityAsOnePhrase() {
		when(source.search(anyString())).thenReturn(List.of());

		service.search(profile, " estágio ", " Campinas ");

		verify(source).search("estágio em Campinas");
	}

	@Test
	void searchWithoutCitySendsOnlyTheKeyword() {
		when(source.search(anyString())).thenReturn(List.of());

		service.search(profile, "estágio", " ");

		verify(source).search("estágio");
	}

	@Test
	void searchWithoutKeywordLooksForAnyJobInTheCity() {
		when(source.search(anyString())).thenReturn(List.of());

		service.search(profile, "", "Campinas");

		verify(source).search("vagas em Campinas");
	}

	@Test
	void whenTheSourceFailsTheStoredJobsComeMarkedAsOutdated() {
		JobPosting stored = job("1", "Estágio em TI");
		when(source.search(anyString())).thenThrow(new JobSourceUnavailableException("fora do ar"));
		when(repository.findByOrderByUpdatedAtDesc(any(Limit.class))).thenReturn(List.of(stored));
		when(repository.savedIds(eq(profile), anyCollection())).thenReturn(List.of());

		JobSearchResponse response = service.search(profile, "estágio", "");

		assertThat(response.outdated()).isTrue();
		assertThat(response.jobs()).extracting(JobResponse::title).containsExactly("Estágio em TI");
	}

	@Test
	void whenTheSourceFailsAndNothingIsStoredTheFailureReachesTheApp() {
		when(source.search(anyString())).thenThrow(new JobSourceUnavailableException("fora do ar"));
		when(repository.findByOrderByUpdatedAtDesc(any(Limit.class))).thenReturn(List.of());

		assertThatThrownBy(() -> service.search(profile, "estágio", ""))
				.isInstanceOf(JobSourceUnavailableException.class);
	}

	@Test
	void anEmptyAnswerFromTheSourceShowsTheStoredJobsAsOutdated() {
		JobPosting stored = job("1", "Estágio em TI");
		when(source.search(anyString())).thenReturn(List.of());
		when(repository.findByOrderByUpdatedAtDesc(any(Limit.class))).thenReturn(List.of(stored));
		when(repository.savedIds(eq(profile), anyCollection())).thenReturn(List.of());

		JobSearchResponse response = service.search(profile, "estágio", "");

		assertThat(response.outdated()).isTrue();
		assertThat(response.jobs()).extracting(JobResponse::title).containsExactly("Estágio em TI");
	}

	@Test
	void anEmptyAnswerWithNothingStoredIsAnEmptyList() {
		when(source.search(anyString())).thenReturn(List.of());
		when(repository.findByOrderByUpdatedAtDesc(any(Limit.class))).thenReturn(List.of());

		JobSearchResponse response = service.search(profile, "estágio", "");

		assertThat(response.jobs()).isEmpty();
		assertThat(response.outdated()).isFalse();
	}

	@Test
	void detailSaysWhetherTheJobIsSaved() {
		JobPosting job = job("1", "Estágio em TI");
		when(repository.findById(job.getId())).thenReturn(Optional.of(job));
		when(repository.isSaved(profile, job.getId())).thenReturn(false);

		assertThat(service.detail(profile, job.getId()).saved()).isFalse();
	}

	@Test
	void savedListComesMarked() {
		when(repository.savedBy(profile)).thenReturn(List.of(job("1", "Estágio em TI")));

		assertThat(service.saved(profile)).extracting(JobResponse::saved).containsExactly(true);
	}

	private static ExternalJob external(String externalId, String title) {
		return new ExternalJob("JSEARCH", externalId, title, null, null, null, null, null,
				"https://a/" + externalId, null);
	}

	private static JobPosting job(String externalId, String title) {
		JobPosting job = JobPosting.fresh(new ExternalJob("JSEARCH", externalId, title, null, null, null, null, null,
				"https://a/" + externalId, null));
		ReflectionTestUtils.setField(job, "id", UUID.randomUUID());
		return job;
	}
}
