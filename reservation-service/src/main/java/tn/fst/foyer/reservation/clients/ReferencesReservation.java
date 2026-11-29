package tn.fst.foyer.reservation.clients;

import feign.FeignException;
import feign.RetryableException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.reservation.dto.ReservationRequest;

@Component
public class ReferencesReservation {
    private final EtudiantClient etudiantClient;
    private final HebergementClient hebergementClient;

    public ReferencesReservation(EtudiantClient etudiantClient, HebergementClient hebergementClient) {
        this.etudiantClient = etudiantClient;
        this.hebergementClient = hebergementClient;
    }

    public void verifier(ReservationRequest request) {
        verifierReference(() -> hebergementClient.verifierExistence(request.idChambre()),
                "Chambre", request.idChambre(), "hebergement-service");
        for (long idEtudiant : request.idsEtudiants()) {
            verifierReference(() -> etudiantClient.verifierExistence(idEtudiant),
                    "Étudiant", idEtudiant, "etudiant-service");
        }
    }

    private void verifierReference(Runnable appel, String resource, long id, String service) {
        try {
            appel.run();
        } catch (FeignException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    resource + " introuvable (identifiant " + id + ")", exception);
        } catch (RetryableException | FeignException.ServiceUnavailable exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service indisponible : " + service, exception);
        } catch (FeignException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Réponse inattendue de " + service, exception);
        }
    }
}
