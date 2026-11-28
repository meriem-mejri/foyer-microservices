package tn.fst.foyer.etudiant.services;

import tn.fst.foyer.etudiant.dto.EtudiantRequest;
import tn.fst.foyer.etudiant.dto.EtudiantResponse;

import java.util.List;

public interface IEtudiantService {
    EtudiantResponse addEtudiant(EtudiantRequest request);
    List<EtudiantResponse> getAllEtudiants();
    EtudiantResponse getEtudiantById(long idEtudiant);
    void deleteEtudiant(long idEtudiant);
    EtudiantResponse updateEtudiant(long idEtudiant, EtudiantRequest request);
}
