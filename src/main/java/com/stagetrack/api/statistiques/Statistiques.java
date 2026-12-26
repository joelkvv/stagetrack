package com.stagetrack.api.statistiques;

import com.stagetrack.api.candidature.Statut;

import java.util.List;
import java.util.Map;

public record Statistiques(long total, long aRelancer, int tauxReponse,
                           Map<Statut, Long> parStatut, List<Mois> parMois) {

    /** mois au format 2026-12 */
    public record Mois(String mois, long nombre) {
    }
}
