package com.stagetrack.api;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Un faux serveur Adzuna répond à la place du vrai : les tests n'utilisent ni clé ni Internet. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:offres;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "adzuna.app-id=mon-id", "adzuna.app-key=cle-tres-secrete", "adzuna.appels-par-minute=4"})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)   // cache et compteur remis à zéro
@ExtendWith(OutputCaptureExtension.class)
class OffreTest {

    private static final String ANNONCES = """
            {"count": 2, "results": [
              {"id": "42", "title": "<strong>Stage</strong> Java &amp; Spring", "description": "Une équipe…",
               "created": "2026-12-20T23:30:00Z", "redirect_url": "https://www.adzuna.fr/land/ad/42",
               "company": {"display_name": "Orange"}, "location": {"display_name": "Rennes", "area": ["France"]}},
              {"id": "43", "title": "Lien dangereux", "redirect_url": "javascript:alert(1)"}
            ]}""";

    private static final List<String> APPELS = Collections.synchronizedList(new ArrayList<>());
    private static volatile int code = 200;
    private static final HttpServer ADZUNA = demarrer();

    @Autowired
    MockMvc mvc;

    @DynamicPropertySource
    static void adresse(DynamicPropertyRegistry registre) {
        registre.add("adzuna.url", () -> "http://localhost:" + ADZUNA.getAddress().getPort() + "/v1/api");
    }

    private static HttpServer demarrer() {
        try {
            HttpServer serveur = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            serveur.createContext("/", echange -> {
                APPELS.add(URLDecoder.decode(echange.getRequestURI().getRawQuery(), StandardCharsets.UTF_8)
                        + " " + echange.getRequestURI().getPath());
                byte[] corps = ANNONCES.getBytes(StandardCharsets.UTF_8);
                echange.getResponseHeaders().add("Content-Type", "application/json;charset=utf-8");
                echange.sendResponseHeaders(code, corps.length);
                echange.getResponseBody().write(corps);
                echange.close();
            });
            serveur.start();
            return serveur;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @AfterAll
    static void arreter() {
        ADZUNA.stop(0);
    }

    @BeforeEach
    void remettreAZero() {
        APPELS.clear();
        code = 200;
    }

    @Test
    void rechercheSansCompteEtTraduitLesAnnonces() throws Exception {
        mvc.perform(get("/api/offres").param("quoi", "C++ & java").param("ou", "Rennes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offres", hasSize(1)))   // le lien dangereux est écarté
                .andExpect(jsonPath("$.offres[0].titre").value("Stage Java & Spring"))
                .andExpect(jsonPath("$.offres[0].entreprise").value("Orange"))
                .andExpect(jsonPath("$.offres[0].extrait").value("Une équipe…"))
                .andExpect(jsonPath("$.offres[0].lieu").value("Rennes"))
                .andExpect(jsonPath("$.offres[0].publieeLe").value("2026-12-21"))   // heure de Paris
                .andExpect(jsonPath("$.suite").value(false));
        assertThat(APPELS).singleElement().asString()
                .contains("what=c++ & java stage&", "where=rennes", "app_id=mon-id", "/v1/api/jobs/fr/search/1");
    }

    @Test
    void laMemeRechercheNAppelleAdzunaQuUneFois() throws Exception {
        mvc.perform(get("/api/offres").param("quoi", "java")).andExpect(status().isOk());
        mvc.perform(get("/api/offres").param("quoi", "  JAVA ")).andExpect(status().isOk());
        assertThat(APPELS).hasSize(1);
        mvc.perform(get("/api/offres").param("quoi", "java").param("stage", "false")).andExpect(status().isOk());
        assertThat(APPELS).hasSize(2);
    }

    @Test
    void leNombreDAppelsEstLimite() throws Exception {
        for (int page = 1; page <= 4; page++) {
            mvc.perform(get("/api/offres").param("quoi", "java").param("page", "" + page)).andExpect(status().isOk());
        }
        mvc.perform(get("/api/offres").param("quoi", "java").param("page", "5")).andExpect(status().isTooManyRequests());
        assertThat(APPELS).hasSize(4);
    }

    @Test
    void lesPannesDAdzunaSontExpliqueesSansMontrerLaCle(CapturedOutput journal) throws Exception {
        for (int panne : new int[]{401, 500}) {
            code = panne;
            String reponse = mvc.perform(get("/api/offres").param("quoi", "java"))
                    .andExpect(status().isBadGateway())
                    .andExpect(jsonPath("$.detail").exists())
                    .andReturn().getResponse().getContentAsString();
            assertThat(reponse).doesNotContain("cle-tres-secrete");
        }
        assertThat(journal.getAll()).contains("code 401").doesNotContain("cle-tres-secrete");
    }

    @Test
    void lesParametresSontControles() throws Exception {
        mvc.perform(get("/api/offres")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/offres").param("quoi", " ")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/offres").param("quoi", "java").param("page", "0")).andExpect(status().isBadRequest());
        assertThat(APPELS).isEmpty();
    }
}
