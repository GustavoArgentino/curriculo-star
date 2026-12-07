package br.com.curriculostar.resume.controller;

import static org.hamcrest.Matchers.hasItem;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.curriculostar.ai.repository.AnalysisRepository;
import br.com.curriculostar.resume.dto.ResumeData;
import br.com.curriculostar.resume.model.Resume;
import br.com.curriculostar.resume.repository.ResumeRepository;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:experiences;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.flyway.enabled=false",
		"spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class ExperienceControllerTest {

	private final UUID profile = UUID.randomUUID();
	private final UUID resumeId = UUID.randomUUID();

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private AnalysisRepository analyses;

	@MockitoBean
	private ResumeRepository resumes;

	@Test
	void createsTheExperiencesAndListsTheCurrentOneFirstThenTheMostRecent() throws Exception {
		ownResume();

		create(experience("Escola Estadual", "2020-02-01", "2020-12-01")).andExpect(status().isCreated());
		create(experience("Mercado Central", "2022-03-01", "2023-01-31")).andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.organization").value("Mercado Central"));
		create(experience("Padaria Pão Bom", "2019-05-01", null)).andExpect(status().isCreated());

		mvc.perform(asProfile(get(path())))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].data.organization").value("Padaria Pão Bom"))
				.andExpect(jsonPath("$[1].data.organization").value("Mercado Central"))
				.andExpect(jsonPath("$[2].data.organization").value("Escola Estadual"));
	}

	@Test
	void experiencesOfAnotherProfilesResumeAreNotFound() throws Exception {
		when(resumes.findByIdAndProfileId(resumeId, profile)).thenReturn(Optional.empty());

		mvc.perform(asProfile(get(path())))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
		create(experience("Mercado Central", "2022-03-01", null)).andExpect(status().isNotFound());
	}

	@Test
	void endBeforeStartReturnsBadRequest() throws Exception {
		ownResume();

		create(experience("Mercado Central", "2022-03-01", "2021-01-01"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fields[*].field").value(hasItem("periodValid")));
	}

	private void ownResume() {
		Resume resume = new Resume(profile, new ResumeData("Estágio em TI", "Ana Souza", null, "ana@email.com", null,
				null, null, null, List.of()));
		when(resumes.findByIdAndProfileId(resumeId, profile)).thenReturn(Optional.of(resume));
	}

	private ResultActions create(String body) throws Exception {
		return mvc.perform(asProfile(post(path())).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private MockHttpServletRequestBuilder asProfile(MockHttpServletRequestBuilder request) {
		return request.with(jwt().jwt(token -> token.subject(profile.toString())));
	}

	private String path() {
		return "/resumes/" + resumeId + "/experiences";
	}

	private static String experience(String organization, String start, String end) {
		String endDate = end == null ? "null" : "\"" + end + "\"";
		return """
				{"type":"JOB","organization":"%s","startDate":"%s","endDate":%s}
				""".formatted(organization, start, endDate);
	}
}
