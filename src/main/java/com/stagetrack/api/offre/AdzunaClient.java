package com.stagetrack.api.offre;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.stagetrack.api.config.HorlogeConfig;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.HtmlUtils;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Parle à l'API Adzuna et traduit sa réponse dans notre format. */
@Component
public class AdzunaClient {

    static final int PAR_PAGE = 20;
    private static final int RAYON_KM = 30;

    private final RestClient http;
    private final AdzunaProprietes proprietes;

    public AdzunaClient(AdzunaProprietes proprietes) {
        this.proprietes = proprietes;
        JdkClientHttpRequestFactory requetes = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build());
        requetes.setReadTimeout(Duration.ofSeconds(8));   // on n'attend pas indéfiniment un service externe
        this.http = RestClient.builder().baseUrl(proprietes.url()).requestFactory(requetes).build();
    }

    public PageOffres chercher(Recherche recherche) {
        Map<String, Object> valeurs = new HashMap<>(Map.of(
                "page", recherche.page(),
                "id", proprietes.appId().strip(),
                "cle", proprietes.appKey().strip(),
                "quoi", recherche.motsCles()));
        Reponse reponse = http.get()
                .uri(uri -> {
                    uri.path("/jobs/fr/search/{page}")
                            .queryParam("app_id", "{id}")
                            .queryParam("app_key", "{cle}")
                            .queryParam("results_per_page", PAR_PAGE)
                            .queryParam("what", "{quoi}")
                            .queryParam("content-type", "application/json");
                    if (!recherche.ou().isEmpty()) {
                        valeurs.put("ou", recherche.ou());
                        uri.queryParam("where", "{ou}").queryParam("distance", RAYON_KM);
                    }
                    return uri.build(valeurs);
                })
                .retrieve()
                .body(Reponse.class);

        List<Annonce> annonces = reponse == null || reponse.results() == null ? List.of() : reponse.results();
        return new PageOffres(
                annonces.stream().filter(Annonce::lienCorrect).map(AdzunaClient::traduire).toList(),
                annonces.size() == PAR_PAGE);
    }

    private static Offre traduire(Annonce a) {
        return new Offre(a.id(), texte(a.title()),
                a.company() == null ? null : texte(a.company().nom()),
                a.location() == null ? null : texte(a.location().nom()),
                texte(a.description()),
                a.created() == null ? null : a.created().atZone(ZoneId.of(HorlogeConfig.FUSEAU)).toLocalDate(),
                a.lien());
    }

    /** Les annonces contiennent parfois des balises HTML : on garde seulement le texte. */
    private static String texte(String brut) {
        return brut == null ? null : HtmlUtils.htmlUnescape(brut.replaceAll("<[^>]*>", "")).strip();
    }

    // Seulement les champs d'Adzuna dont on a besoin
    private record Reponse(List<Annonce> results) {
    }

    private record Annonce(String id, String title, String description, Instant created,
                           @JsonProperty("redirect_url") String lien, Nom company, Nom location) {
        boolean lienCorrect() {
            return lien != null && lien.matches("https?://.+");
        }
    }

    private record Nom(@JsonProperty("display_name") String nom) {
    }
}
