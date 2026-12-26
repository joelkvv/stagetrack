package com.stagetrack.api.demo;

import com.stagetrack.api.candidature.Candidature;
import com.stagetrack.api.candidature.CandidatureRepository;
import com.stagetrack.api.candidature.CandidatureRequete;
import com.stagetrack.api.candidature.Statut;
import com.stagetrack.api.utilisateur.JetonReponse;
import com.stagetrack.api.utilisateur.JetonService;
import com.stagetrack.api.utilisateur.Utilisateur;
import com.stagetrack.api.utilisateur.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Un recruteur peut essayer sans s'inscrire : chacun reçoit son propre compte, effacé après 24 h. */
@Service
public class DemoService {

    private static final int DEMOS_MAX = 300;
    private static final Duration DUREE_DE_VIE = Duration.ofHours(24);

    private final UtilisateurRepository utilisateurs;
    private final CandidatureRepository candidatures;
    private final JetonService jetons;
    private final Clock horloge;

    public DemoService(UtilisateurRepository utilisateurs, CandidatureRepository candidatures,
                       JetonService jetons, Clock horloge) {
        this.utilisateurs = utilisateurs;
        this.candidatures = candidatures;
        this.jetons = jetons;
        this.horloge = horloge;
    }

    @Transactional
    public JetonReponse ouvrir() {
        if (utilisateurs.countByDemoTrue() >= DEMOS_MAX) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Trop de démonstrations en cours, réessayez plus tard");
        }
        // « ! » n'est pas une empreinte BCrypt : personne ne peut se connecter avec un mot de passe
        Utilisateur visiteur = utilisateurs.save(new Utilisateur(
                "demo-" + UUID.randomUUID() + "@stagetrack.invalid", "!", "Camille", true));
        candidatures.saveAll(exemples(visiteur, LocalDate.now(horloge)));
        return jetons.creer(visiteur);
    }

    @Scheduled(fixedDelayString = "PT1H")
    @Transactional
    public void effacerAnciennes() {
        utilisateurs.supprimerDemosAvant(Instant.now(horloge).minus(DUREE_DE_VIE));
    }

    private static List<Candidature> exemples(Utilisateur u, LocalDate jour) {
        return List.of(
                exemple(u, "Atelier Numérique", "Stage développeur backend Java", "Rennes", jour.minusDays(2), jour.plusDays(5), Statut.ENVOYEE,
                        "Annonce trouvée sur le site de l’école."),
                exemple(u, "Banque Horizon", "Stage API Spring Boot", "Paris", jour.minusDays(9), jour.minusDays(1), Statut.ENVOYEE, null),
                exemple(u, "Studio Marée", "Stage développeur React", "Nantes", jour.minusDays(16), jour, Statut.RELANCEE,
                        "Relance faite par e-mail."),
                exemple(u, "Santé Connect", "Stage développeur fullstack", "Rennes", jour.minusDays(24), null, Statut.ENTRETIEN,
                        "Revoir les tests et la sécurité avant l’entretien."),
                exemple(u, "Mobilité Ouest", "Stage développeur web", "Lorient", jour.minusDays(41), null, Statut.REFUSEE, null),
                exemple(u, "Énergie Claire", "Stage ingénieur logiciel", "Lyon", jour.minusDays(55), null, Statut.REFUSEE, null),
                exemple(u, "Coopérative Data", "Stage backend et données", "Télétravail", jour.minusDays(70), null, Statut.ACCEPTEE,
                        "Réponse à donner."));
    }

    private static Candidature exemple(Utilisateur u, String entreprise, String poste, String lieu, LocalDate envoi,
                                       LocalDate relance, Statut statut, String notes) {
        return new Candidature(u, new CandidatureRequete(entreprise, poste, lieu, null, notes, envoi, relance, statut));
    }
}
