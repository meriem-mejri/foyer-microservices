package tn.fst.foyer.hebergement.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.hebergement.entities.Bloc;

public interface BlocRepository extends JpaRepository<Bloc, Long> {
    boolean existsByFoyerIdFoyer(long idFoyer);
}
