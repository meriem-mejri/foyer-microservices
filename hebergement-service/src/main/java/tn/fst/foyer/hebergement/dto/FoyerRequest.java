package tn.fst.foyer.hebergement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FoyerRequest(
        @NotBlank String nomFoyer,
        @NotNull @Positive Long capaciteFoyer
) {
}
