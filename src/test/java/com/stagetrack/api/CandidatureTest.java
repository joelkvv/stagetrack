package com.stagetrack.api;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CandidatureTest extends BaseIntegrationTest {

    @Test
    void creerLireModifierSupprimer() throws Exception {
        String awa = inscrire("awa@exemple.fr");
        int id = ajouter(awa, "Orange", "2026-01-10", null, "ENVOYEE");

        mvc.perform(avec(awa, get("/api/candidatures/{id}", id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entreprise").value("Orange"))
                .andExpect(jsonPath("$.dateEnvoi").value("2026-01-10"));

        mvc.perform(json(avec(awa, put("/api/candidatures/{id}", id)), corps("Orange", "2026-01-10", null, "ENTRETIEN")))
                .andExpect(status().isOk());
        mvc.perform(avec(awa, get("/api/candidatures/{id}", id)))
                .andExpect(jsonPath("$.statut").value("ENTRETIEN"));

        mvc.perform(avec(awa, delete("/api/candidatures/{id}", id))).andExpect(status().isNoContent());
        mvc.perform(avec(awa, get("/api/candidatures/{id}", id)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Candidature introuvable"));
    }

    @Test
    void personneNeVoitNiNeToucheLesCandidaturesDUnAutre() throws Exception {
        String awa = inscrire("awa@exemple.fr");
        String karim = inscrire("karim@exemple.fr");
        int id = ajouter(awa, "Orange", "2026-01-10", null, "ENVOYEE");

        mvc.perform(avec(karim, get("/api/candidatures"))).andExpect(jsonPath("$", hasSize(0)));
        mvc.perform(avec(karim, get("/api/candidatures/{id}", id))).andExpect(status().isNotFound());
        mvc.perform(json(avec(karim, put("/api/candidatures/{id}", id)), corps("Pirate", "2026-01-10", null, "ENVOYEE")))
                .andExpect(status().isNotFound());
        mvc.perform(avec(karim, post("/api/candidatures/{id}/relance", id))).andExpect(status().isNotFound());
        mvc.perform(avec(karim, delete("/api/candidatures/{id}", id))).andExpect(status().isNotFound());

        mvc.perform(avec(awa, get("/api/candidatures/{id}", id))).andExpect(jsonPath("$.entreprise").value("Orange"));
    }

    @Test
    void filtrerEtChercher() throws Exception {
        String awa = inscrire("awa@exemple.fr");
        ajouter(awa, "Orange", "2026-01-10", null, "ENVOYEE");
        ajouter(awa, "100% Web", "2026-02-10", null, "REFUSEE");

        mvc.perform(avec(awa, get("/api/candidatures")))
                .andExpect(jsonPath("$[0].entreprise").value("100% Web"))   // la plus récente d'abord
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(avec(awa, get("/api/candidatures").param("statut", "ENVOYEE")))
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(avec(awa, get("/api/candidatures").param("recherche", "oRaN")))
                .andExpect(jsonPath("$[0].entreprise").value("Orange"));
        mvc.perform(avec(awa, get("/api/candidatures").param("recherche", "%")))
                .andExpect(jsonPath("$", hasSize(1)));   // % est cherché comme un simple caractère
    }

    @Test
    void lesDonneesIncorrectesSontRefusees() throws Exception {
        String awa = inscrire("awa@exemple.fr");
        mvc.perform(json(avec(awa, post("/api/candidatures")), """
                        {"entreprise": " ", "poste": "Stage", "lien": "javascript:alert(1)", "statut": "ENVOYEE"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.entreprise").value("L’entreprise est obligatoire"))
                .andExpect(jsonPath("$.erreurs.lien").exists())
                .andExpect(jsonPath("$.erreurs.dateEnvoi").exists());
        mvc.perform(json(avec(awa, post("/api/candidatures")), corps("Orange", "2026-01-10", null, "BIDON")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void relancerRepousseLeRappelDUneSemaine() throws Exception {
        LocalDate aujourdhui = LocalDate.now(ZoneId.of("Europe/Paris"));
        String awa = inscrire("awa@exemple.fr");
        int attente = ajouter(awa, "Orange", "2026-01-10", aujourdhui.toString(), "ENVOYEE");
        int refusee = ajouter(awa, "Autre", "2026-01-10", null, "REFUSEE");

        mvc.perform(avec(awa, get("/api/candidatures/{id}", attente))).andExpect(jsonPath("$.aRelancer").value(true));
        mvc.perform(avec(awa, post("/api/candidatures/{id}/relance", attente)))
                .andExpect(jsonPath("$.statut").value("RELANCEE"))
                .andExpect(jsonPath("$.dateRelance").value(aujourdhui.plusDays(7).toString()))
                .andExpect(jsonPath("$.aRelancer").value(false));
        mvc.perform(avec(awa, post("/api/candidatures/{id}/relance", refusee))).andExpect(status().isConflict());
    }
}
