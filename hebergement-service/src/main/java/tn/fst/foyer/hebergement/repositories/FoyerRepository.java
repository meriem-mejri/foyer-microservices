package tn.fst.foyer.hebergement.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.hebergement.entities.Foyer;

public interface FoyerRepository extends JpaRepository<Foyer, Long> {
}
