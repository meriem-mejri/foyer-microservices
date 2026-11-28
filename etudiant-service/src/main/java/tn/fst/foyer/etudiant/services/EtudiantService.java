package tn.fst.foyer.etudiant.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.etudiant.dto.EtudiantRequest;
import tn.fst.foyer.etudiant.dto.EtudiantResponse;
import tn.fst.foyer.etudiant.entities.Etudiant;
import tn.fst.foyer.etudiant.repositories.EtudiantRepository;

import java.util.List;
import java.util.stream.StreamSupport;

@Service
public class EtudiantService implements IEtudiantService {
    private final EtudiantRepository etudiantRepository;

    public EtudiantService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    @Override
    public EtudiantResponse addEtudiant(EtudiantRequest request) {
        Etudiant etudiant = new Etudiant(request.nomEtudiant(), request.prenomEtudiant(),
                request.cinEtudiant(), request.dateNaissance());
        return EtudiantResponse.from(etudiantRepository.save(etudiant));
    }

    @Override
    public List<EtudiantResponse> getAllEtudiants() {
        return StreamSupport.stream(etudiantRepository.findAll().spliterator(), false)
                .map(EtudiantResponse::from)
                .toList();
    }

    @Override
    public EtudiantResponse getEtudiantById(long idEtudiant) {
        return EtudiantResponse.from(findEtudiant(idEtudiant));
    }

    @Override
    public void deleteEtudiant(long idEtudiant) {
        etudiantRepository.deleteById(idEtudiant);
    }

    @Override
    @Transactional
    public EtudiantResponse updateEtudiant(long idEtudiant, EtudiantRequest request) {
        Etudiant etudiant = findEtudiant(idEtudiant);
        etudiant.modifier(request.nomEtudiant(), request.prenomEtudiant(),
                request.cinEtudiant(), request.dateNaissance());
        return EtudiantResponse.from(etudiant);
    }

    private Etudiant findEtudiant(long idEtudiant) {
        return etudiantRepository.findById(idEtudiant)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étudiant introuvable"));
    }
}
