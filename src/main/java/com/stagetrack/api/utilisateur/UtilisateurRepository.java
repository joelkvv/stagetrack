package com.stagetrack.api.utilisateur;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByDemoTrue();

    @Modifying
    @Query("delete from Utilisateur u where u.demo = true and u.creeLe < :limite")
    int supprimerDemosAvant(Instant limite);
}
