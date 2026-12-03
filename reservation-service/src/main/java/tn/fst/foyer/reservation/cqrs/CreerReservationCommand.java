package tn.fst.foyer.reservation.cqrs;

import java.util.Set;
import java.util.UUID;

public record CreerReservationCommand(UUID idAgregat, long idChambre,
                                     int anneeUniversitaire, Set<Long> idsEtudiants) {
    public CreerReservationCommand {
        idsEtudiants = Set.copyOf(idsEtudiants);
    }
}
