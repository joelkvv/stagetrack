package com.stagetrack.api.utilisateur;

import jakarta.validation.constraints.NotBlank;

public record ConnexionRequete(
        @NotBlank(message = "L’e-mail est obligatoire") String email,
        @NotBlank(message = "Le mot de passe est obligatoire") String motDePasse) {
}
