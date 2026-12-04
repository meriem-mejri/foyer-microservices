package tn.fst.foyer.reservation.services;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseType;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.reservation.clients.ReferencesReservation;
import tn.fst.foyer.reservation.dto.ReservationRequest;
import tn.fst.foyer.reservation.dto.ReservationResponse;
import tn.fst.foyer.reservation.cqrs.CreerReservationCommand;
import tn.fst.foyer.reservation.cqrs.ReservationQueries;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class ReservationService {
    private final ReferencesReservation referencesReservation;
    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;

    public ReservationService(ReferencesReservation referencesReservation, CommandGateway commandGateway,
                              QueryGateway queryGateway) {
        this.referencesReservation = referencesReservation;
        this.commandGateway = commandGateway;
        this.queryGateway = queryGateway;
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
            Optional<ReservationResponse> reservation;
            try {
                reservation = consulterProjection(idAgregat);
            } catch (ResponseStatusException exception) {
                // Axon a confirmé la commande : laisser le client suivre la projection.
                if (exception.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
                    return Optional.empty();
                }
                throw exception;
            }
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
        return lire(new ReservationQueries.ParAgregat(idAgregat),
                ResponseTypes.optionalInstanceOf(ReservationResponse.class));
    }

    public ReservationResponse consulter(long id) {
        return lire(new ReservationQueries.ParId(id), ResponseTypes.optionalInstanceOf(ReservationResponse.class))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
    }

    public List<ReservationResponse> lister() {
        return lire(ReservationQueries.Toutes.INSTANCE, ResponseTypes.instanceOf(ReservationQueries.ResultatListe.class))
                .reservations();
    }

    private <R> R lire(Object requete, ResponseType<R> type) {
        try {
            return queryGateway.query(requete, type).get(3, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Attente de la requête Axon interrompue", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Projection des réservations indisponible", exception);
        }
    }
}
