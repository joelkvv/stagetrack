package com.stagetrack.api.candidature;

import com.stagetrack.api.utilisateur.Utilisateur;
import com.stagetrack.api.utilisateur.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CandidatureService {

    private static final int JOURS_AVANT_NOUVELLE_RELANCE = 7;

    private final CandidatureRepository candidatures;
    private final UtilisateurRepository utilisateurs;
    private final Clock horloge;

    public CandidatureService(CandidatureRepository candidatures, UtilisateurRepository utilisateurs, Clock horloge) {
        this.candidatures = candidatures;
        this.utilisateurs = utilisateurs;
        this.horloge = horloge;
    }

    public List<CandidatureReponse> lister(Long utilisateurId, Statut statut, String recherche) {
        Collection<Statut> statuts = statut == null ? EnumSet.allOf(Statut.class) : EnumSet.of(statut);
        // % et _ ont un sens spécial dans LIKE : on les neutralise
        String texte = recherche == null ? "" : recherche.strip().toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return candidatures.chercher(utilisateurId, statuts, "%" + texte + "%").stream().map(this::reponse).toList();
    }

    public CandidatureReponse trouver(Long utilisateurId, Long id) {
        return reponse(charger(utilisateurId, id));
    }

    @Transactional
    public CandidatureReponse creer(Long utilisateurId, CandidatureRequete requete) {
        Utilisateur utilisateur = utilisateurs.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Ce compte n’existe plus"));
        return reponse(candidatures.save(new Candidature(utilisateur, requete)));
    }

    @Transactional
    public CandidatureReponse modifier(Long utilisateurId, Long id, CandidatureRequete requete) {
        Candidature candidature = charger(utilisateurId, id);
        candidature.modifier(requete);   // JPA enregistre le changement à la fin de la transaction
        return reponse(candidature);
    }

    @Transactional
    public CandidatureReponse relancer(Long utilisateurId, Long id) {
        Candidature candidature = charger(utilisateurId, id);
        if (!Statut.EN_ATTENTE.contains(candidature.getStatut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette candidature a déjà reçu une réponse");
        }
        candidature.relancer(LocalDate.now(horloge).plusDays(JOURS_AVANT_NOUVELLE_RELANCE));
        return reponse(candidature);
    }

    @Transactional
    public void supprimer(Long utilisateurId, Long id) {
        candidatures.delete(charger(utilisateurId, id));
    }

    private Candidature charger(Long utilisateurId, Long id) {
        return candidatures.findByIdAndUtilisateurId(id, utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    private CandidatureReponse reponse(Candidature candidature) {
        return CandidatureReponse.de(candidature, LocalDate.now(horloge));
    }
}
