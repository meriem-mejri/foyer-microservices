package tn.fst.foyer.hebergement.dto;

public record BlocResponse(
        Long idBloc,
        String nomBloc,
        Long capaciteBloc,
        Long idFoyer
) {
}
