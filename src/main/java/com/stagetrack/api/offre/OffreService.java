package com.stagetrack.api.offre;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

/** Protège le quota gratuit : résultats gardés 15 minutes en mémoire et nombre d'appels limité. */
@Service
public class OffreService {

    private static final Logger log = LoggerFactory.getLogger(OffreService.class);
    private static final Duration DUREE_CACHE = Duration.ofMinutes(15);
    private static final int TAILLE_CACHE = 200;

    private final AdzunaClient adzuna;
    private final AdzunaProprietes proprietes;
    private final Clock horloge;

    private final Map<Recherche, Resultat> cache = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Recherche, Resultat> plusAncien) {
            return size() > TAILLE_CACHE;
        }
    };
    private final Deque<Instant> derniersAppels = new ArrayDeque<>();

    public OffreService(AdzunaClient adzuna, AdzunaProprietes proprietes, Clock horloge) {
        this.adzuna = adzuna;
        this.proprietes = proprietes;
        this.horloge = horloge;
    }

    public PageOffres chercher(String quoi, String ou, boolean stage, int page) {
        if (!proprietes.configure()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "La recherche d’offres n’est pas encore activée : il manque la clé Adzuna");
        }
        Recherche recherche = new Recherche(quoi, ou, stage, page);
        PageOffres connue = lireCacheOuReserverAppel(recherche);
        if (connue != null) {
            return connue;
        }
        PageOffres trouvee = appeler(recherche);
        synchronized (this) {
            cache.remove(recherche);   // pour la remettre en dernière position
            cache.put(recherche, new Resultat(trouvee, horloge.instant()));
        }
        return trouvee;
    }

    private synchronized PageOffres lireCacheOuReserverAppel(Recherche recherche) {
        Instant maintenant = horloge.instant();
        Resultat resultat = cache.get(recherche);
        if (resultat != null && resultat.date().plus(DUREE_CACHE).isAfter(maintenant)) {
            return resultat.page();
        }
        Instant ilYAUneMinute = maintenant.minusSeconds(60);
        while (!derniersAppels.isEmpty() && derniersAppels.peekFirst().isBefore(ilYAUneMinute)) {
            derniersAppels.removeFirst();
        }
        if (derniersAppels.size() >= proprietes.appelsParMinute()) {
            throw tropDeRecherches();
        }
        derniersAppels.addLast(maintenant);
        return null;
    }

    private PageOffres appeler(Recherche recherche) {
        try {
            return adzuna.chercher(recherche);
        } catch (HttpClientErrorException e) {
            // on note seulement le code : l'adresse appelée contient la clé
            log.warn("Adzuna a refusé la recherche : code {}", e.getStatusCode().value());
            if (e.getStatusCode().value() == 429) {
                throw tropDeRecherches();
            }
            boolean cleRefusee = e.getStatusCode().value() == 401 || e.getStatusCode().value() == 403;
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, cleRefusee
                    ? "Adzuna a refusé la clé : vérifiez l’identifiant et la clé"
                    : "Adzuna n’a pas compris cette recherche, essayez d’autres mots");
        } catch (RestClientException e) {
            log.warn("Adzuna ne répond pas : {}", e.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Adzuna ne répond pas, réessayez dans un instant");
        }
    }

    private static ResponseStatusException tropDeRecherches() {
        return new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "Trop de recherches en ce moment, réessayez dans une minute");
    }

    private record Resultat(PageOffres page, Instant date) {
    }
}
