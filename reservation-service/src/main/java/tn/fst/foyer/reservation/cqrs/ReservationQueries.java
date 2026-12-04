package tn.fst.foyer.reservation.cqrs;

import tn.fst.foyer.reservation.dto.ReservationResponse;

import java.util.List;
import java.util.UUID;

public final class ReservationQueries {
    private ReservationQueries() {
    }

    public record ParId(long idReservation) {
    }

    public record ParAgregat(UUID idAgregat) {
    }

    public enum Toutes {
        INSTANCE
    }

    public record ResultatListe(List<ReservationResponse> reservations) {
    }
}
