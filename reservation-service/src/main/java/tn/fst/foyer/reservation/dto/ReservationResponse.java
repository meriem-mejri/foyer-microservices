package tn.fst.foyer.reservation.dto;

import tn.fst.foyer.reservation.entities.Reservation;

import java.util.Set;

public record ReservationResponse(
        Long idReservation,
        long idChambre,
        int anneeUniversitaire,
        Set<Long> idsEtudiants
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(reservation.getIdReservation(), reservation.getIdChambre(),
                reservation.getAnneeUniversitaire(), reservation.getIdsEtudiants());
    }
}
