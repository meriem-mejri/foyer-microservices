package tn.fst.foyer.reservation.cqrs;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class ReservationAggregate {
    @AggregateIdentifier
    private UUID idAgregat;

    protected ReservationAggregate() {
    }

    @CommandHandler
    public ReservationAggregate(CreerReservationCommand commande) {
        if (commande.idAgregat() == null || commande.idChambre() <= 0
                || commande.anneeUniversitaire() < 1900 || commande.anneeUniversitaire() > 9998
                || commande.idsEtudiants().isEmpty()
                || commande.idsEtudiants().stream().anyMatch(id -> id <= 0)) {
            throw new IllegalArgumentException("Données de réservation invalides");
        }

        apply(new ReservationCreee(commande.idAgregat(), commande.idChambre(),
                commande.anneeUniversitaire(), commande.idsEtudiants()));
    }

    @EventSourcingHandler
    public void on(ReservationCreee evenement) {
        idAgregat = evenement.idAgregat();
    }
}
