package tn.fst.foyer.hebergement.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.hebergement.dto.BlocRequest;
import tn.fst.foyer.hebergement.dto.BlocResponse;
import tn.fst.foyer.hebergement.services.HebergementService;

import java.util.List;

@RestController
@RequestMapping("/blocs")
public class BlocController {
    private final HebergementService hebergementService;

    public BlocController(HebergementService hebergementService) {
        this.hebergementService = hebergementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BlocResponse creer(@Valid @RequestBody BlocRequest request) {
        return hebergementService.creerBloc(request);
    }

    @GetMapping("/{id}")
    public BlocResponse consulter(@PathVariable("id") long id) {
        return hebergementService.consulterBloc(id);
    }

    @GetMapping
    public List<BlocResponse> lister() {
        return hebergementService.listerBlocs();
    }
}
