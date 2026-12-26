package com.stagetrack.api.candidature;

import com.stagetrack.api.utilisateur.Utilisateur;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.Objects;

/** Une ligne de la table « candidature ». */
@Entity
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Utilisateur utilisateur;

    private String entreprise;
    private String poste;
    private String lieu;
    private String lien;
    private String notes;
    private LocalDate dateEnvoi;
    private LocalDate dateRelance;
    private LocalDate relanceEnvoyeeLe;   // jour du dernier e-mail de rappel

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Statut statut;

    protected Candidature() {   // demandé par JPA
    }

    public Candidature(Utilisateur utilisateur, CandidatureRequete requete) {
        this.utilisateur = utilisateur;
        modifier(requete);
    }

    public final void modifier(CandidatureRequete r) {
        entreprise = r.entreprise().strip();
        poste = r.poste().strip();
        lieu = vide(r.lieu());
        lien = vide(r.lien());
        notes = vide(r.notes());
        dateEnvoi = r.dateEnvoi();
        statut = r.statut();
        planifierRelance(r.dateRelance());
    }

    /** L'utilisateur vient de relancer l'entreprise : prochain rappel à la date donnée. */
    public void relancer(LocalDate prochaine) {
        statut = Statut.RELANCEE;
        planifierRelance(prochaine);
    }

    public void rappelEnvoye(LocalDate jour) {
        relanceEnvoyeeLe = jour;
    }

    private void planifierRelance(LocalDate date) {
        if (!Objects.equals(date, dateRelance)) {
            relanceEnvoyeeLe = null;   // nouvelle date, donc nouveau rappel
        }
        dateRelance = date;
    }

    private static String vide(String texte) {
        return texte == null || texte.isBlank() ? null : texte.strip();
    }

    public Long getId() { return id; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public String getEntreprise() { return entreprise; }
    public String getPoste() { return poste; }
    public String getLieu() { return lieu; }
    public String getLien() { return lien; }
    public String getNotes() { return notes; }
    public LocalDate getDateEnvoi() { return dateEnvoi; }
    public LocalDate getDateRelance() { return dateRelance; }
    public LocalDate getRelanceEnvoyeeLe() { return relanceEnvoyeeLe; }
    public Statut getStatut() { return statut; }
}
