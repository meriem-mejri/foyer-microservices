package tn.fst.foyer.etudiant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record EtudiantRequest(
        @NotBlank String nomEtudiant,
        @NotBlank String prenomEtudiant,
        @NotNull @Positive Long cinEtudiant,
        @NotNull @Past LocalDate dateNaissance
) {
}
