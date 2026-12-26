package com.stagetrack.api.utilisateur;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder encodeur;
    private final JetonService jetons;
    private final String empreinteFactice;

    public AuthService(UtilisateurRepository utilisateurs, PasswordEncoder encodeur, JetonService jetons) {
        this.utilisateurs = utilisateurs;
        this.encodeur = encodeur;
        this.jetons = jetons;
        this.empreinteFactice = encodeur.encode("personne");
    }

    public JetonReponse inscrire(InscriptionRequete requete) {
        if (requete.motDePasse().getBytes(StandardCharsets.UTF_8).length > 72) {   // limite de BCrypt
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce mot de passe est trop long");
        }
        String email = normaliser(requete.email());
        if (utilisateurs.existsByEmail(email)) {
            throw emailDejaPris();
        }
        try {
            return jetons.creer(utilisateurs.save(new Utilisateur(
                    email, encodeur.encode(requete.motDePasse()), requete.prenom().strip(), false)));
        } catch (DataIntegrityViolationException e) {   // deux inscriptions au même instant
            throw emailDejaPris();
        }
    }

    public JetonReponse connecter(ConnexionRequete requete) {
        Utilisateur utilisateur = utilisateurs.findByEmail(normaliser(requete.email())).orElse(null);
        // on vérifie toujours une empreinte : le temps de réponse ne révèle pas si l'e-mail existe
        String empreinte = utilisateur == null ? empreinteFactice : utilisateur.getMotDePasse();
        boolean correct = encodeur.matches(requete.motDePasse(), empreinte);
        if (utilisateur == null || !correct) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou mot de passe incorrect");
        }
        return jetons.creer(utilisateur);
    }

    private static String normaliser(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static ResponseStatusException emailDejaPris() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Un compte existe déjà avec cet e-mail");
    }
}
