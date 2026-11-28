package tn.fst.foyer.etudiant.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.etudiant.dto.EtudiantRequest;
import tn.fst.foyer.etudiant.dto.EtudiantResponse;
import tn.fst.foyer.etudiant.services.IEtudiantService;

import java.time.LocalDate;
import java.util.List;

@RestController
public class EtudiantController {
    private final IEtudiantService etudiantService;

    public EtudiantController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @PostMapping("/etudiants")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponse addEtudiant(@Valid @RequestBody EtudiantRequest request) {
        return etudiantService.addEtudiant(request);
    }

    @PostMapping("/api/etudiants/add")
    public EtudiantResponse addEtudiantLegacy(@Valid @RequestBody EtudiantRequest request) {
        return etudiantService.addEtudiant(request);
    }

    @GetMapping({"/etudiants", "/api/etudiants/getAll"})
    public List<EtudiantResponse> getAllEtudiants() {
        return etudiantService.getAllEtudiants();
    }

    @GetMapping("/etudiants/{idEtudiant}")
    public EtudiantResponse getEtudiant(@PathVariable long idEtudiant) {
        return etudiantService.getEtudiantById(idEtudiant);
    }

    @GetMapping("/api/etudiants/get")
    public EtudiantResponse getEtudiantLegacy(@RequestParam long idEtudiant) {
        return etudiantService.getEtudiantById(idEtudiant);
    }

    @DeleteMapping("/api/etudiants/delete/{idEtudiant}")
    public void deleteEtudiant(@PathVariable long idEtudiant) {
        etudiantService.deleteEtudiant(idEtudiant);
    }

    @PutMapping("/api/etudiants/update")
    public EtudiantResponse updateEtudiant(@Valid @RequestBody EtudiantUpdate request) {
        return etudiantService.updateEtudiant(request.idEtudiant(), new EtudiantRequest(
                request.nomEtudiant(), request.prenomEtudiant(), request.cinEtudiant(), request.dateNaissance()));
    }

    public record EtudiantUpdate(
            @NotNull @Positive Long idEtudiant,
            @NotBlank String nomEtudiant,
            @NotBlank String prenomEtudiant,
            @NotNull @Positive Long cinEtudiant,
            @NotNull @Past LocalDate dateNaissance
    ) {
    }
}
