package tn.fst.foyer.hebergement.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.fst.foyer.hebergement.entities.Chambre;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    boolean existsByBlocIdBloc(long idBloc);
}
