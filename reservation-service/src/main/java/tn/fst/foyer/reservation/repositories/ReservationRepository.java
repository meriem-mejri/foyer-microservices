package tn.fst.foyer.reservation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.reservation.entities.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
