package tn.fst.foyer.etudiant.dto;

import tn.fst.foyer.etudiant.entities.Etudiant;

import java.time.LocalDate;

public record EtudiantResponse(
        Long idEtudiant,
        String nomEtudiant,
        String prenomEtudiant,
        long cinEtudiant,
        LocalDate dateNaissance
) {
    public static EtudiantResponse from(Etudiant etudiant) {
        return new EtudiantResponse(etudiant.getIdEtudiant(), etudiant.getNomEtudiant(),
                etudiant.getPrenomEtudiant(), etudiant.getCinEtudiant(), etudiant.getDateNaissance());
    }
}
