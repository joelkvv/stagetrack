package com.stagetrack.api.utilisateur;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String motDePasse;   // jamais en clair : c'est l'empreinte BCrypt
    private String prenom;
    private boolean demo;
    private Instant creeLe;

    protected Utilisateur() {    // demandé par JPA
    }

    public Utilisateur(String email, String motDePasse, String prenom, boolean demo) {
        this.email = email;
        this.motDePasse = motDePasse;
        this.prenom = prenom;
        this.demo = demo;
        this.creeLe = Instant.now();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getMotDePasse() { return motDePasse; }
    public String getPrenom() { return prenom; }
    public boolean isDemo() { return demo; }
    public Instant getCreeLe() { return creeLe; }
}
