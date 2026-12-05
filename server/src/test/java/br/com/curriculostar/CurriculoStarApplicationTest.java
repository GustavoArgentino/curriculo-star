package br.com.curriculostar;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.com.curriculostar.ai.repository.AnalysisRepository;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:curriculostar;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.flyway.enabled=false",
		"spring.jpa.hibernate.ddl-auto=none"
})
@AutoConfigureMockMvc
class CurriculoStarApplicationTest {

	@MockitoBean
	private AnalysisRepository analyses;

	@Autowired
	private MockMvc mvc;

	@Test
	void healthRespondsWithoutAuthentication() throws Exception {
		mvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void unknownRouteForSignedInUserReturnsNotFoundProblemInPortuguese() throws Exception {
		mvc.perform(get("/rota-que-nao-existe").with(jwt()))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.title").value("Não encontrado"))
				.andExpect(jsonPath("$.detail").value("O recurso não foi encontrado."));
	}
}
