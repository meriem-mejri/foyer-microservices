package tn.fst.foyer.etudiant.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tn.fst.foyer.etudiant.entities.Etudiant;

@Repository
public interface EtudiantRepository extends CrudRepository<Etudiant,Long> {

    Etudiant findByCinEtudiant(long cinEtudiant);
}
