package tn.fst.foyer.reservation.clients;

import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.reservation.dto.ReservationRequest;

@Component
public class ReferencesReservation {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReferencesReservation.class);

    private final EtudiantClient etudiantClient;
    private final HebergementClient hebergementClient;
    private final Retry retry;
    private final RateLimiter rateLimiter;
    private final CircuitBreaker etudiantBreaker;
    private final CircuitBreaker hebergementBreaker;

    public ReferencesReservation(EtudiantClient etudiantClient, HebergementClient hebergementClient,
                                 RetryRegistry retryRegistry, RateLimiterRegistry rateLimiterRegistry,
                                 CircuitBreakerRegistry circuitBreakerRegistry) {
        this.etudiantClient = etudiantClient;
        this.hebergementClient = hebergementClient;
        this.retry = retryRegistry.retry("lectureReferences");
        this.rateLimiter = rateLimiterRegistry.rateLimiter("reservations");
        this.etudiantBreaker = journaliser(circuitBreakerRegistry.circuitBreaker("etudiant-service"));
        this.hebergementBreaker = journaliser(circuitBreakerRegistry.circuitBreaker("hebergement-service"));
        this.retry.getEventPublisher().onRetry(event -> LOGGER.warn(
                "Retry {} : relance {} dans {} ms ({})", event.getName(),
                event.getNumberOfRetryAttempts(), event.getWaitInterval().toMillis(),
                event.getLastThrowable().getClass().getSimpleName()));
    }

    public void verifier(ReservationRequest request) {
        if (!rateLimiter.acquirePermission()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Limite de réservations atteinte. Réessayez dans un instant.");
        }

        verifierReference(() -> hebergementClient.verifierExistence(request.idChambre()),
                "Chambre", request.idChambre(), hebergementBreaker);
        for (long idEtudiant : request.idsEtudiants()) {
            verifierReference(() -> etudiantClient.verifierExistence(idEtudiant),
                    "Étudiant", idEtudiant, etudiantBreaker);
        }
    }

    private void verifierReference(Runnable appel, String resource, long id, CircuitBreaker circuitBreaker) {
        String service = circuitBreaker.getName();
        try {
            circuitBreaker.executeRunnable(() -> retry.executeRunnable(appel));
        } catch (CallNotPermittedException exception) {
            throw fallback("Circuit ouvert pour " + service, exception);
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    resource + " introuvable (identifiant " + id + ")", exception);
        } catch (RetryableException | FeignException.ServiceUnavailable exception) {
            throw fallback("Service indisponible : " + service, exception);
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Réponse inattendue de " + service, exception);
        }
    }

    private ResponseStatusException fallback(String message, RuntimeException exception) {
        LOGGER.warn("Fallback réservation : {}", message);
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, message, exception);
    }

    private CircuitBreaker journaliser(CircuitBreaker circuitBreaker) {
        circuitBreaker.getEventPublisher().onStateTransition(event -> LOGGER.info(
                "Circuit Breaker {} : {}", event.getCircuitBreakerName(), event.getStateTransition()));
        return circuitBreaker;
    }
}
