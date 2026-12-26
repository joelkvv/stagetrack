package com.stagetrack.api.utilisateur;

import com.stagetrack.api.config.StagetrackProprietes;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

/** Fabrique le jeton signé que l'interface renvoie à chaque requête. */
@Service
public class JetonService {

    private final JwtEncoder encodeur;
    private final StagetrackProprietes proprietes;

    public JetonService(JwtEncoder encodeur, StagetrackProprietes proprietes) {
        this.encodeur = encodeur;
        this.proprietes = proprietes;
    }

    public JetonReponse creer(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        JwtClaimsSet contenu = JwtClaimsSet.builder()
                .subject(utilisateur.getId().toString())
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(proprietes.jwtDuree()))
                .build();
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        String jeton = encodeur.encode(JwtEncoderParameters.from(entete, contenu)).getTokenValue();
        return new JetonReponse(jeton, utilisateur.getPrenom(), utilisateur.isDemo());
    }
}
