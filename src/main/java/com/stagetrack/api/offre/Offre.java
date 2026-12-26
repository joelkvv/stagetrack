package com.stagetrack.api.offre;

import java.time.LocalDate;

/** Une offre trouvée chez Adzuna. Elle n'est jamais enregistrée dans notre base. */
public record Offre(String id, String titre, String entreprise, String lieu, String extrait,
                    LocalDate publieeLe, String lien) {
}
