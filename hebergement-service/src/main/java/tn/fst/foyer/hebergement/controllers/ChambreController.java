package tn.fst.foyer.hebergement.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.hebergement.dto.ChambreRequest;
import tn.fst.foyer.hebergement.dto.ChambreResponse;
import tn.fst.foyer.hebergement.services.HebergementService;

import java.util.List;

@RestController
@RequestMapping("/chambres")
public class ChambreController {
    private final HebergementService hebergementService;

    public ChambreController(HebergementService hebergementService) {
        this.hebergementService = hebergementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChambreResponse creer(@Valid @RequestBody ChambreRequest request) {
        return hebergementService.creerChambre(request);
    }

    @GetMapping("/{id}")
    public ChambreResponse consulter(@PathVariable("id") long id) {
        return hebergementService.consulterChambre(id);
    }

    @GetMapping
    public List<ChambreResponse> lister() {
        return hebergementService.listerChambres();
    }
    @PutMapping("/{id}")
    public ChambreResponse modifier(@PathVariable("id") long id, @Valid @RequestBody ChambreRequest request) {
        return hebergementService.modifierChambre(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") long id) {
        hebergementService.supprimerChambre(id);
    }
}
