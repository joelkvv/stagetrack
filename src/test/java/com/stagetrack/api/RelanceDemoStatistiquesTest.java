package com.stagetrack.api;

import com.jayway.jsonpath.JsonPath;
import com.stagetrack.api.demo.DemoService;
import com.stagetrack.api.relance.RelanceService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RelanceDemoStatistiquesTest extends BaseIntegrationTest {

    @Autowired
    RelanceService relances;
    @Autowired
    DemoService demo;

    private final LocalDate aujourdhui = LocalDate.now(ZoneId.of("Europe/Paris"));

    @Test
    void unSeulEmailParPersonneEtUneSeuleFois() throws Exception {
        String awa = inscrire("awa@exemple.fr");
        ajouter(awa, "Orange", "2026-01-10", aujourdhui.toString(), "ENVOYEE");
        ajouter(awa, "Capgemini", "2026-01-10", aujourdhui.minusDays(2).toString(), "RELANCEE");
        ajouter(awa, "Plus tard", "2026-01-10", aujourdhui.plusDays(1).toString(), "ENVOYEE");
        ajouter(awa, "Refus", "2026-01-10", aujourdhui.toString(), "REFUSEE");

        relances.envoyerRappels();
        relances.envoyerRappels();

        ArgumentCaptor<SimpleMailMessage> envoye = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, times(1)).send(envoye.capture());
        assertThat(envoye.getValue().getTo()).containsExactly("awa@exemple.fr");
        assertThat(envoye.getValue().getText()).contains("Orange", "Capgemini").doesNotContain("Plus tard", "Refus");
    }

    @Test
    void siLEnvoiEchoueOnReessaie() throws Exception {
        ajouter(inscrire("awa@exemple.fr"), "Orange", "2026-01-10", aujourdhui.toString(), "ENVOYEE");
        doThrow(new MailSendException("panne")).when(mail).send(any(SimpleMailMessage.class));
        relances.envoyerRappels();
        doNothing().when(mail).send(any(SimpleMailMessage.class));
        relances.envoyerRappels();
        relances.envoyerRappels();
        verify(mail, times(2)).send(any(SimpleMailMessage.class));
    }

    @Test
    void laDemoEstRemplieSansEmailPuisEffacee() throws Exception {
        String reponse = mvc.perform(post("/api/auth/demo"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.demo").value(true))
                .andReturn().getResponse().getContentAsString();
        String visiteur = JsonPath.read(reponse, "$.jeton");
        mvc.perform(avec(visiteur, get("/api/candidatures"))).andExpect(jsonPath("$", hasSize(7)));

        relances.envoyerRappels();
        verify(mail, never()).send(any(SimpleMailMessage.class));

        inscrire("awa@exemple.fr");
        demo.effacerAnciennes();
        assertThat(sql.queryForObject("select count(*) from utilisateur", Integer.class)).isEqualTo(2);
        sql.update("update utilisateur set cree_le = cree_le - interval '25 hours'");
        demo.effacerAnciennes();
        assertThat(sql.queryForObject("select email from utilisateur", String.class)).isEqualTo("awa@exemple.fr");
        assertThat(sql.queryForObject("select count(*) from candidature", Integer.class)).isZero();
    }

    @Test
    void statistiques() throws Exception {
        String awa = inscrire("awa@exemple.fr");
        mvc.perform(avec(awa, get("/api/statistiques")))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.tauxReponse").value(0));

        ajouter(awa, "A", aujourdhui.toString(), aujourdhui.toString(), "ENVOYEE");
        ajouter(awa, "B", aujourdhui.toString(), null, "ENTRETIEN");
        ajouter(awa, "C", aujourdhui.minusYears(1).toString(), null, "REFUSEE");
        ajouter(inscrire("karim@exemple.fr"), "D", aujourdhui.toString(), null, "ACCEPTEE");

        mvc.perform(avec(awa, get("/api/statistiques")))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.aRelancer").value(1))
                .andExpect(jsonPath("$.tauxReponse").value(67))
                .andExpect(jsonPath("$.parStatut.ACCEPTEE").value(0))
                .andExpect(jsonPath("$.parMois", hasSize(6)))
                .andExpect(jsonPath("$.parMois[5].mois").value(aujourdhui.toString().substring(0, 7)))
                .andExpect(jsonPath("$.parMois[5].nombre").value(2));
    }
}
