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
import tn.fst.foyer.hebergement.dto.FoyerRequest;
import tn.fst.foyer.hebergement.dto.FoyerResponse;
import tn.fst.foyer.hebergement.services.HebergementService;

import java.util.List;

@RestController
@RequestMapping("/foyers")
public class FoyerController {
    private final HebergementService hebergementService;

    public FoyerController(HebergementService hebergementService) {
        this.hebergementService = hebergementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoyerResponse creer(@Valid @RequestBody FoyerRequest request) {
        return hebergementService.creerFoyer(request);
    }

    @GetMapping("/{id}")
    public FoyerResponse consulter(@PathVariable("id") long id) {
        return hebergementService.consulterFoyer(id);
    }

    @GetMapping
    public List<FoyerResponse> lister() {
        return hebergementService.listerFoyers();
    }
    @PutMapping("/{id}")
    public FoyerResponse modifier(@PathVariable("id") long id, @Valid @RequestBody FoyerRequest request) {
        return hebergementService.modifierFoyer(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") long id) {
        hebergementService.supprimerFoyer(id);
    }
}
