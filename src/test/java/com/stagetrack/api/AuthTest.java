package com.stagetrack.api;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthTest extends BaseIntegrationTest {

    @Test
    void inscriptionPuisConnexion() throws Exception {
        inscrire("awa@exemple.fr");

        mvc.perform(json(post("/api/auth/connexion"), """
                        {"email": " AWA@exemple.fr ", "motDePasse": "motdepasse"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prenom").value("Awa"))
                .andExpect(jsonPath("$.jeton").isNotEmpty());
    }

    @Test
    void leMotDePasseNEstJamaisEnregistreEnClair() throws Exception {
        inscrire("awa@exemple.fr");
        assertThat(sql.queryForObject("select mot_de_passe from utilisateur", String.class)).startsWith("$2");
    }

    @Test
    void memeReponseSiLEmailOuLeMotDePasseEstFaux() throws Exception {
        inscrire("awa@exemple.fr");
        for (String corps : new String[]{
                "{\"email\": \"awa@exemple.fr\", \"motDePasse\": \"mauvais-mot\"}",
                "{\"email\": \"inconnu@exemple.fr\", \"motDePasse\": \"motdepasse\"}"}) {
            mvc.perform(json(post("/api/auth/connexion"), corps))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("E-mail ou mot de passe incorrect"));
        }
    }

    @Test
    void deuxComptesNePeuventPasAvoirLeMemeEmail() throws Exception {
        inscrire("awa@exemple.fr");
        mvc.perform(json(post("/api/auth/inscription"), """
                        {"prenom": "Awa", "email": "Awa@Exemple.fr", "motDePasse": "motdepasse"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void lesChampsSontControles() throws Exception {
        mvc.perform(json(post("/api/auth/inscription"), """
                        {"prenom": "", "email": "pas-un-email", "motDePasse": "court"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.prenom").exists())
                .andExpect(jsonPath("$.erreurs.email").exists())
                .andExpect(jsonPath("$.erreurs.motDePasse").exists());
    }

    @Test
    void sansJetonOuAvecUnFauxJetonLAccesEstRefuse() throws Exception {
        String jeton = inscrire("awa@exemple.fr");
        mvc.perform(get("/api/candidatures")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/statistiques")).andExpect(status().isUnauthorized());
        String signatureModifiee = jeton.substring(0, jeton.lastIndexOf('.') + 1) + "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA";
        mvc.perform(avec(signatureModifiee, get("/api/candidatures"))).andExpect(status().isUnauthorized());
    }
}
