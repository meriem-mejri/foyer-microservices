package tn.fst.foyer.hebergement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BlocRequest(
        @NotBlank String nomBloc,
        @NotNull @Positive Long capaciteBloc,
        @NotNull @Positive Long idFoyer
) {
}
