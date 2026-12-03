package tn.fst.foyer.reservation.cqrs;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReservationProcessingConfiguration {
    @Bean
    ConfigurerModule reservationProjectionErrorHandler() {
        return configurer -> configurer.eventProcessing().registerListenerInvocationErrorHandler(
                "reservations-mysql", configuration -> PropagatingErrorHandler.instance());
    }
}
