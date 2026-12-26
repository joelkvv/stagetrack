package com.stagetrack.api.relance;

import com.stagetrack.api.candidature.Candidature;
import com.stagetrack.api.candidature.CandidatureRepository;
import com.stagetrack.api.candidature.Statut;
import com.stagetrack.api.config.HorlogeConfig;
import com.stagetrack.api.config.StagetrackProprietes;
import com.stagetrack.api.utilisateur.Utilisateur;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Chaque matin, un seul e-mail par personne avec les entreprises à relancer. */
@Service
public class RelanceService {

    private static final Logger log = LoggerFactory.getLogger(RelanceService.class);

    private final CandidatureRepository candidatures;
    private final ObjectProvider<JavaMailSender> messagerie;   // absente si aucun serveur mail n'est configuré
    private final StagetrackProprietes proprietes;
    private final Clock horloge;

    public RelanceService(CandidatureRepository candidatures, ObjectProvider<JavaMailSender> messagerie,
                          StagetrackProprietes proprietes, Clock horloge) {
        this.candidatures = candidatures;
        this.messagerie = messagerie;
        this.proprietes = proprietes;
        this.horloge = horloge;
    }

    @Scheduled(cron = "${stagetrack.relances-cron}", zone = HorlogeConfig.FUSEAU)
    @Transactional
    public void envoyerRappels() {
        JavaMailSender mail = messagerie.getIfAvailable();
        if (mail == null) {
            log.info("Aucun serveur mail configuré : pas de rappel envoyé");
            return;
        }
        LocalDate aujourdhui = LocalDate.now(horloge);
        Map<Utilisateur, List<Candidature>> parPersonne = candidatures
                .rappelsAEnvoyer(Statut.EN_ATTENTE, aujourdhui).stream()
                .collect(Collectors.groupingBy(Candidature::getUtilisateur, LinkedHashMap::new, Collectors.toList()));

        parPersonne.forEach((personne, liste) -> {
            try {
                mail.send(message(personne, liste));
                liste.forEach(c -> c.rappelEnvoye(aujourdhui));
            } catch (MailException e) {   // on réessaiera demain, et les autres personnes reçoivent le leur
                log.warn("Rappel non envoyé à l'utilisateur {} : {}", personne.getId(), e.getMessage());
            }
        });
    }

    private SimpleMailMessage message(Utilisateur personne, List<Candidature> liste) {
        String lignes = liste.stream()
                .map(c -> "- " + c.getEntreprise() + " : " + c.getPoste())
                .collect(Collectors.joining("\n"));
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(proprietes.emailExpediteur());
        message.setTo(personne.getEmail());
        message.setSubject("StageTrack : candidatures à relancer");
        message.setText("Bonjour " + personne.getPrenom() + ",\n\nC’est le moment de relancer :\n\n"
                + lignes + "\n\nBon courage !\nStageTrack");
        return message;
    }
}
