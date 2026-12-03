package tn.fst.foyer.reservation.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "etudiant-service")
public interface EtudiantClient {
    @GetMapping("/etudiants/{id}")
    Reference lire(@PathVariable("id") long id);

    record Reference(Long idEtudiant) {
    }
}
