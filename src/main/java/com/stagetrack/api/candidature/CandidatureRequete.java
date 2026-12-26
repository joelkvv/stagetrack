package com.stagetrack.api.candidature;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Ce que l'utilisateur envoie. Pas d'id : c'est le serveur qui le choisit. */
public record CandidatureRequete(
        @NotBlank(message = "L’entreprise est obligatoire")
        @Size(max = 120, message = "120 caractères maximum")
        String entreprise,

        @NotBlank(message = "Le poste est obligatoire")
        @Size(max = 160, message = "160 caractères maximum")
        String poste,

        @Size(max = 120, message = "120 caractères maximum")
        String lieu,

        @Size(max = 500, message = "500 caractères maximum")
        @Pattern(regexp = "^\\s*(https?://\\S+)?\\s*$", message = "Le lien doit commencer par http:// ou https://")
        String lien,

        @Size(max = 2000, message = "2000 caractères maximum")
        String notes,

        @NotNull(message = "La date d’envoi est obligatoire")
        LocalDate dateEnvoi,

        LocalDate dateRelance,

        @NotNull(message = "Le statut est obligatoire")
        Statut statut) {
}
