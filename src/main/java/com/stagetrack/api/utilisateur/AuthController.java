package com.stagetrack.api.utilisateur;

import com.stagetrack.api.demo.DemoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@SecurityRequirements   // ces routes n'ont pas besoin de jeton
public class AuthController {

    private final AuthService service;
    private final DemoService demo;

    public AuthController(AuthService service, DemoService demo) {
        this.service = service;
        this.demo = demo;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public JetonReponse inscrire(@Valid @RequestBody InscriptionRequete requete) {
        return service.inscrire(requete);
    }

    @PostMapping("/connexion")
    public JetonReponse connecter(@Valid @RequestBody ConnexionRequete requete) {
        return service.connecter(requete);
    }

    @PostMapping("/demo")
    @ResponseStatus(HttpStatus.CREATED)
    public JetonReponse essayer() {
        return demo.ouvrir();
    }
}
