package com.stagetrack.api.candidature;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CandidatureRepository extends JpaRepository<Candidature, Long> {

    /** On cherche toujours avec le propriétaire : personne ne peut lire les données d'un autre. */
    Optional<Candidature> findByIdAndUtilisateurId(Long id, Long utilisateurId);

    @Query("""
            select c from Candidature c
            where c.utilisateur.id = :utilisateurId
              and c.statut in :statuts
              and (lower(c.entreprise) like :motif escape '!' or lower(c.poste) like :motif escape '!')
            order by c.dateEnvoi desc, c.id desc
            """)
    List<Candidature> chercher(Long utilisateurId, Collection<Statut> statuts, String motif);

    @Query("select c.statut as statut, count(c) as nombre from Candidature c "
            + "where c.utilisateur.id = :utilisateurId group by c.statut")
    List<ParStatut> compterParStatut(Long utilisateurId);

    @Query("select year(c.dateEnvoi) as annee, month(c.dateEnvoi) as mois, count(c) as nombre from Candidature c "
            + "where c.utilisateur.id = :utilisateurId and c.dateEnvoi >= :debut "
            + "group by year(c.dateEnvoi), month(c.dateEnvoi)")
    List<ParMois> compterParMois(Long utilisateurId, LocalDate debut);

    long countByUtilisateurIdAndStatutInAndDateRelanceLessThanEqual(
            Long utilisateurId, Collection<Statut> statuts, LocalDate jour);

    /** Les rappels à envoyer par e-mail, toutes personnes confondues (sauf les comptes de démo). */
    @Query("""
            select c from Candidature c join fetch c.utilisateur u
            where u.demo = false and c.statut in :statuts
              and c.dateRelance <= :jour and c.relanceEnvoyeeLe is null
            order by u.id, c.dateRelance
            """)
    List<Candidature> rappelsAEnvoyer(Collection<Statut> statuts, LocalDate jour);

    interface ParStatut {
        Statut getStatut();
        long getNombre();
    }

    interface ParMois {
        int getAnnee();
        int getMois();
        long getNombre();
    }
}
