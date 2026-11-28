package tn.fst.foyer.hebergement.dto;

import tn.fst.foyer.hebergement.entities.enumerations.TypeChambre;

public record ChambreResponse(
        Long idChambre,
        Long numeroChambre,
        TypeChambre typeChambre,
        Long idBloc,
        Long idFoyer
) {
}
