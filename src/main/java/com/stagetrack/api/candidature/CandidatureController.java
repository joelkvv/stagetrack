package com.stagetrack.api.candidature;

import com.stagetrack.api.utilisateur.UtilisateurConnecte;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/candidatures")
public class CandidatureController {

    private final CandidatureService service;

    public CandidatureController(CandidatureService service) {
        this.service = service;
    }

    @GetMapping
    public List<CandidatureReponse> lister(@UtilisateurConnecte Long moi,
                                           @RequestParam(required = false) Statut statut,
                                           @RequestParam(required = false) String recherche) {
        return service.lister(moi, statut, recherche);
    }

    @GetMapping("/{id}")
    public CandidatureReponse trouver(@UtilisateurConnecte Long moi, @PathVariable Long id) {
        return service.trouver(moi, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureReponse creer(@UtilisateurConnecte Long moi, @Valid @RequestBody CandidatureRequete requete) {
        return service.creer(moi, requete);
    }

    @PutMapping("/{id}")
    public CandidatureReponse modifier(@UtilisateurConnecte Long moi, @PathVariable Long id,
                                       @Valid @RequestBody CandidatureRequete requete) {
        return service.modifier(moi, id, requete);
    }

    @PostMapping("/{id}/relance")
    public CandidatureReponse relancer(@UtilisateurConnecte Long moi, @PathVariable Long id) {
        return service.relancer(moi, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@UtilisateurConnecte Long moi, @PathVariable Long id) {
        service.supprimer(moi, id);
    }
}
