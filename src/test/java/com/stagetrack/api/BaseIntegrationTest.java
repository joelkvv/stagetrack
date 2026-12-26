package com.stagetrack.api;

import com.jayway.jsonpath.JsonPath;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Démarre toute l'application sur un vrai PostgreSQL, partagé par les tests et vidé avant chacun. */
@SpringBootTest
@AutoConfigureMockMvc
abstract class BaseIntegrationTest {

    private static final EmbeddedPostgres POSTGRES = demarrer();

    @Autowired
    protected MockMvc mvc;
    @Autowired
    protected JdbcTemplate sql;
    @MockitoBean
    protected JavaMailSender mail;

    @DynamicPropertySource
    static void base(DynamicPropertyRegistry registre) {
        registre.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
        registre.add("spring.datasource.username", () -> "postgres");
        registre.add("spring.datasource.password", () -> "postgres");
        registre.add("stagetrack.jwt-secret", () -> "cle-uniquement-pour-les-tests-0123456789");
    }

    private static EmbeddedPostgres demarrer() {
        try {
            return EmbeddedPostgres.start();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @BeforeEach
    void viderLaBase() {
        sql.update("delete from utilisateur");
    }

    /** Crée un compte et renvoie son jeton. */
    protected String inscrire(String email) throws Exception {
        String reponse = mvc.perform(json(post("/api/auth/inscription"), """
                        {"prenom": "Awa", "email": "%s", "motDePasse": "motdepasse"}""".formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.jeton");
    }

    /** Crée une candidature et renvoie son id. */
    protected int ajouter(String jeton, String entreprise, String envoi, String relance, String statut) throws Exception {
        String reponse = mvc.perform(json(avec(jeton, post("/api/candidatures")),
                        corps(entreprise, envoi, relance, statut)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.id");
    }

    protected static String corps(String entreprise, String envoi, String relance, String statut) {
        return """
                {"entreprise": "%s", "poste": "Stage backend", "dateEnvoi": "%s", "dateRelance": %s, "statut": "%s"}"""
                .formatted(entreprise, envoi, relance == null ? "null" : "\"" + relance + "\"", statut);
    }

    protected static MockHttpServletRequestBuilder avec(String jeton, MockHttpServletRequestBuilder requete) {
        return requete.header("Authorization", "Bearer " + jeton);
    }

    protected static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requete, String corps) {
        return requete.contentType(MediaType.APPLICATION_JSON).content(corps);
    }
}
