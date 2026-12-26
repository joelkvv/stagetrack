package com.stagetrack.api.candidature;

import java.time.LocalDate;

/** Ce que l'API renvoie. aRelancer est calculé par le serveur. */
public record CandidatureReponse(
        Long id, String entreprise, String poste, String lieu, String lien, String notes,
        LocalDate dateEnvoi, LocalDate dateRelance, Statut statut, boolean aRelancer) {

    static CandidatureReponse de(Candidature c, LocalDate aujourdhui) {
        boolean aRelancer = Statut.EN_ATTENTE.contains(c.getStatut())
                && c.getDateRelance() != null && !c.getDateRelance().isAfter(aujourdhui);
        return new CandidatureReponse(c.getId(), c.getEntreprise(), c.getPoste(), c.getLieu(), c.getLien(),
                c.getNotes(), c.getDateEnvoi(), c.getDateRelance(), c.getStatut(), aRelancer);
    }
}
