package com.stagetrack.api.statistiques;

import com.stagetrack.api.utilisateur.UtilisateurConnecte;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatistiquesController {

    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    @GetMapping("/api/statistiques")
    public Statistiques calculer(@UtilisateurConnecte Long moi) {
        return service.calculer(moi);
    }
}
