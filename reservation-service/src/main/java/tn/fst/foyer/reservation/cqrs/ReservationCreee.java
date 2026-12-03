package tn.fst.foyer.reservation.cqrs;

import java.util.Set;
import java.util.UUID;

public record ReservationCreee(UUID idAgregat, long idChambre,
                              int anneeUniversitaire, Set<Long> idsEtudiants) {
    public ReservationCreee {
        idsEtudiants = Set.copyOf(idsEtudiants);
    }
}
