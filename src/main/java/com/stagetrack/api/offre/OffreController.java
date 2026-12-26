package com.stagetrack.api.offre;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Route publique : les conditions d'Adzuna demandent que les offres soient visibles sans compte. */
@RestController
@SecurityRequirements
public class OffreController {

    private final OffreService service;

    public OffreController(OffreService service) {
        this.service = service;
    }

    @GetMapping("/api/offres")
    public PageOffres chercher(@RequestParam @NotBlank @Size(max = 100) String quoi,
                               @RequestParam(defaultValue = "") @Size(max = 100) String ou,
                               @RequestParam(defaultValue = "true") boolean stage,
                               @RequestParam(defaultValue = "1") @Min(1) @Max(20) int page) {
        return service.chercher(quoi, ou, stage, page);
    }
}
