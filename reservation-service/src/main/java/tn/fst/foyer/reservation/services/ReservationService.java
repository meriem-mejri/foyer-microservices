package tn.fst.foyer.reservation.services;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.reservation.clients.ReferencesReservation;
import tn.fst.foyer.reservation.dto.ReservationRequest;
import tn.fst.foyer.reservation.dto.ReservationResponse;
import tn.fst.foyer.reservation.cqrs.CreerReservationCommand;
import tn.fst.foyer.reservation.repositories.ReservationRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final ReferencesReservation referencesReservation;
    private final CommandGateway commandGateway;

    public ReservationService(ReservationRepository reservationRepository,
                              ReferencesReservation referencesReservation, CommandGateway commandGateway) {
        this.reservationRepository = reservationRepository;
        this.referencesReservation = referencesReservation;
        this.commandGateway = commandGateway;
    }

    public UUID demanderCreation(ReservationRequest request) {
        referencesReservation.verifier(request);
        UUID idAgregat = UUID.randomUUID();
        try {
            commandGateway.send(new CreerReservationCommand(idAgregat, request.idChambre(),
                    request.anneeUniversitaire(), request.idsEtudiants())).get(10, TimeUnit.SECONDS);
            return idAgregat;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Attente de la commande interrompue", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Création non confirmée par Axon", exception);
        }
    }

    public Optional<ReservationResponse> attendreProjection(UUID idAgregat) {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        do {
            Optional<ReservationResponse> reservation = consulterProjection(idAgregat);
            if (reservation.isPresent()) {
                return reservation;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            }
        } while (System.nanoTime() < limite);
        return Optional.empty();
    }

    public Optional<ReservationResponse> consulterProjection(UUID idAgregat) {
        return reservationRepository.findByIdAgregat(idAgregat.toString()).map(ReservationResponse::from);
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
