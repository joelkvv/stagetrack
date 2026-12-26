package com.stagetrack.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccueilController {

    @GetMapping("/api/accueil")
    public String accueil() {
        return "Bienvenue sur StageTrack";
    }

    


}