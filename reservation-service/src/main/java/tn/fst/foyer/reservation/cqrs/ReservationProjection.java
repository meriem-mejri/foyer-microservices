package tn.fst.foyer.reservation.cqrs;

import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.fst.foyer.reservation.entities.Reservation;
import tn.fst.foyer.reservation.repositories.ReservationRepository;

@Component
@ProcessingGroup("reservations-mysql")
public class ReservationProjection {
    private final ReservationRepository repository;

    public ReservationProjection(ReservationRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(ReservationCreee evenement) {
        if (!repository.existsByIdAgregat(evenement.idAgregat().toString())) {
            repository.save(new Reservation(evenement.idAgregat(), evenement.idChambre(),
                    evenement.anneeUniversitaire(), evenement.idsEtudiants()));
        }
    }
}
