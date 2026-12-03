package tn.fst.foyer.reservation.cqrs;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

class ReservationAggregateTest {
    private final AggregateTestFixture<ReservationAggregate> fixture =
            new AggregateTestFixture<>(ReservationAggregate.class);

    @Test
    void publieReservationCreeePourUneCommandeValide() {
        UUID idAgregat = UUID.randomUUID();
        Set<Long> etudiants = Set.of(1L, 2L);

        fixture.givenNoPriorActivity()
                .when(new CreerReservationCommand(idAgregat, 1L, 2026, etudiants))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ReservationCreee(idAgregat, 1L, 2026, etudiants));
    }

    @Test
    void rejetteUneCommandeSansEtudiantsSansPublierEvenement() {
        fixture.givenNoPriorActivity()
                .when(new CreerReservationCommand(UUID.randomUUID(), 1L, 2026, Set.of()))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }
}
