package com.stagetrack.api.candidature;

import java.util.Set;

public enum Statut {
    ENVOYEE, RELANCEE, ENTRETIEN, ACCEPTEE, REFUSEE;

    /** L'entreprise n'a pas encore répondu : on peut relancer. */
    public static final Set<Statut> EN_ATTENTE = Set.of(ENVOYEE, RELANCEE);
}
