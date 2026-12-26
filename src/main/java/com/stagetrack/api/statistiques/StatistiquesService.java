package com.stagetrack.api.statistiques;

import com.stagetrack.api.candidature.CandidatureRepository;
import com.stagetrack.api.candidature.Statut;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Service
@Transactional(readOnly = true)
public class StatistiquesService {

    private static final int NOMBRE_DE_MOIS = 6;

    private final CandidatureRepository candidatures;
    private final Clock horloge;

    public StatistiquesService(CandidatureRepository candidatures, Clock horloge) {
        this.candidatures = candidatures;
        this.horloge = horloge;
    }

    public Statistiques calculer(Long utilisateurId) {
        LocalDate aujourdhui = LocalDate.now(horloge);

        // la base compte, Java complète avec des zéros
        Map<Statut, Long> parStatut = new EnumMap<>(Statut.class);
        for (Statut statut : Statut.values()) {
            parStatut.put(statut, 0L);
        }
        candidatures.compterParStatut(utilisateurId).forEach(l -> parStatut.put(l.getStatut(), l.getNombre()));

        long total = parStatut.values().stream().mapToLong(Long::longValue).sum();
        long enAttente = Statut.EN_ATTENTE.stream().mapToLong(parStatut::get).sum();
        int tauxReponse = total == 0 ? 0 : (int) Math.round(100.0 * (total - enAttente) / total);

        long aRelancer = candidatures.countByUtilisateurIdAndStatutInAndDateRelanceLessThanEqual(
                utilisateurId, Statut.EN_ATTENTE, aujourdhui);

        return new Statistiques(total, aRelancer, tauxReponse, parStatut,
                parMois(utilisateurId, YearMonth.from(aujourdhui)));
    }

    private List<Statistiques.Mois> parMois(Long utilisateurId, YearMonth dernier) {
        YearMonth premier = dernier.minusMonths(NOMBRE_DE_MOIS - 1);
        Map<YearMonth, Long> nombres = new HashMap<>();
        candidatures.compterParMois(utilisateurId, premier.atDay(1))
                .forEach(l -> nombres.put(YearMonth.of(l.getAnnee(), l.getMois()), l.getNombre()));
        return IntStream.range(0, NOMBRE_DE_MOIS)
                .mapToObj(premier::plusMonths)
                .map(mois -> new Statistiques.Mois(mois.toString(), nombres.getOrDefault(mois, 0L)))
                .toList();
    }
}
