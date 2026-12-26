package com.stagetrack.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** L'application démarre aussi sans PostgreSQL (H2), avec sa documentation. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE")
@AutoConfigureMockMvc
class StagetrackApiApplicationTests {

	@Autowired
	MockMvc mvc;

	@Test
	void demarreSurH2() throws Exception {
		mvc.perform(get("/api/accueil")).andExpect(status().isOk());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
		mvc.perform(post("/api/auth/demo")).andExpect(status().isCreated());
		// sans clé Adzuna, tout le reste marche et la recherche dit pourquoi elle est absente
		mvc.perform(get("/api/offres").param("quoi", "java")).andExpect(status().isServiceUnavailable());
	}

}
