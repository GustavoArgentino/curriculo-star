package br.com.curriculostar.resume.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import br.com.curriculostar.ai.repository.AnalysisRepository;
import br.com.curriculostar.resume.model.Resume;
import br.com.curriculostar.resume.repository.ResumeRepository;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:resumes;DB_CLOSE_DELAY=-1;NON_KEYWORDS=YEAR",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.flyway.enabled=false",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ResumeControllerTest {

	private static final String VALID_RESUME = """
			{"data":{"title":"Estágio em TI","fullName":"Ana Souza","email":"ana@email.com","skills":["Excel"],"noFormalExperience":false},"experiences":[],"educations":[],"languages":[],"courses":[]}
			""";

	private final UUID profile = UUID.randomUUID();

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private AnalysisRepository analyses;

	@MockitoBean
	private ResumeRepository resumes;

	@Test
	void createsTheResumeForTheSignedInProfileAndListsIt() throws Exception {
		when(resumes.save(any(Resume.class))).thenAnswer(call -> call.getArgument(0));

		mvc.perform(post("/resumes").with(jwt().jwt(token -> token.subject(profile.toString())))
						.contentType(MediaType.APPLICATION_JSON).content(VALID_RESUME))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.title").value("Estágio em TI"))
				.andExpect(jsonPath("$.data.skills[0]").value("Excel"));

		ArgumentCaptor<Resume> saved = ArgumentCaptor.forClass(Resume.class);
		verify(resumes).save(saved.capture());
		assertThat(ReflectionTestUtils.getField(saved.getValue(), "profileId")).isEqualTo(profile);

		when(resumes.findByProfileIdOrderByUpdatedAtDesc(profile)).thenReturn(List.of(saved.getValue()));
		mvc.perform(get("/resumes").with(jwt().jwt(token -> token.subject(profile.toString()))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Estágio em TI"));
	}

	@Test
	void resumeOfAnotherProfileIsNotFound() throws Exception {
		UUID otherProfilesResume = UUID.randomUUID();
		when(resumes.findByIdAndProfileId(otherProfilesResume, profile)).thenReturn(Optional.empty());

		mvc.perform(get("/resumes/" + otherProfilesResume).with(jwt().jwt(token -> token.subject(profile.toString()))))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void invalidResumeReturnsBadRequestWithTheFields() throws Exception {
		mvc.perform(post("/resumes").with(jwt().jwt(token -> token.subject(profile.toString())))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"data":{"title":"","fullName":"Ana Souza","email":"sem-arroba","skills":[],"noFormalExperience":false},"experiences":[],"educations":[],"languages":[],"courses":[]}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fields[*].field").value(hasItem("data.title")))
				.andExpect(jsonPath("$.fields[*].field").value(hasItem("data.email")));

		verify(resumes, never()).save(any(Resume.class));
	}
}
