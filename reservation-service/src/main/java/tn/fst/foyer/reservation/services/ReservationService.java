package tn.fst.foyer.reservation.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.reservation.dto.ReservationRequest;
import tn.fst.foyer.reservation.dto.ReservationResponse;
import tn.fst.foyer.reservation.entities.Reservation;
import tn.fst.foyer.reservation.repositories.ReservationRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservationService {
    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public ReservationResponse creer(ReservationRequest request) {
        Reservation reservation = new Reservation(request.idChambre(), request.anneeUniversitaire(),
                request.idsEtudiants());
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    public ReservationResponse consulter(long id) {
        return reservationRepository.findById(id)
                .map(ReservationResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
    }

    public List<ReservationResponse> lister() {
        return reservationRepository.findAll().stream().map(ReservationResponse::from).toList();
    }
}
