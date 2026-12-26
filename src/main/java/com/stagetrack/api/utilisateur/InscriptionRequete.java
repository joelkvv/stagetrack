package com.stagetrack.api.utilisateur;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InscriptionRequete(
        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 80, message = "80 caractères maximum")
        String prenom,

        @NotBlank(message = "L’e-mail est obligatoire")
        @Email(message = "Cet e-mail n’est pas valide")
        @Size(max = 254, message = "254 caractères maximum")
        String email,

        @NotNull(message = "Le mot de passe est obligatoire")
        @Size(min = 8, max = 72, message = "Entre 8 et 72 caractères")
        String motDePasse) {
}
