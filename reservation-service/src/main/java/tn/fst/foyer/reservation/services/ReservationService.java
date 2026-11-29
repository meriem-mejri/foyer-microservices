package tn.fst.foyer.reservation.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.reservation.clients.ReferencesReservation;
import tn.fst.foyer.reservation.dto.ReservationRequest;
import tn.fst.foyer.reservation.dto.ReservationResponse;
import tn.fst.foyer.reservation.entities.Reservation;
import tn.fst.foyer.reservation.repositories.ReservationRepository;

import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final ReferencesReservation referencesReservation;

    public ReservationService(ReservationRepository reservationRepository,
                              ReferencesReservation referencesReservation) {
        this.reservationRepository = reservationRepository;
        this.referencesReservation = referencesReservation;
    }

    public ReservationResponse creer(ReservationRequest request) {
        referencesReservation.verifier(request);
        Reservation reservation = new Reservation(request.idChambre(), request.anneeUniversitaire(),
                request.idsEtudiants());
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional(readOnly = true)
    public ReservationResponse consulter(long id) {
        return reservationRepository.findById(id)
                .map(ReservationResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> lister() {
        return reservationRepository.findAll().stream().map(ReservationResponse::from).toList();
    }
}
