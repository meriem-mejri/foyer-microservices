package tn.fst.foyer.reservation.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.reservation.entities.Reservation;

import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByIdAgregat(String idAgregat);

    @EntityGraph(attributePaths = "idsEtudiants")
    Optional<Reservation> findByIdAgregat(String idAgregat);
}
