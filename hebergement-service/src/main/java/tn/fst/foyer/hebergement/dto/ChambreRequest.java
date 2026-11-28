package tn.fst.foyer.hebergement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.fst.foyer.hebergement.entities.enumerations.TypeChambre;

public record ChambreRequest(
        @NotNull @Positive Long numeroChambre,
        @NotNull TypeChambre typeChambre,
        @NotNull @Positive Long idBloc
) {
}
