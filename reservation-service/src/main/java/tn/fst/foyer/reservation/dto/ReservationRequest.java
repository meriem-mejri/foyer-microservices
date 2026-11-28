package tn.fst.foyer.reservation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Set;

public record ReservationRequest(
        @NotNull @Positive Long idChambre,
        @NotNull @Min(1900) @Max(9998) Integer anneeUniversitaire,
        @NotEmpty Set<@NotNull @Positive Long> idsEtudiants
) {
}
