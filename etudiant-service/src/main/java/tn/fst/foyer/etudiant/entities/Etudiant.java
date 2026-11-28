package tn.fst.foyer.etudiant.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Etudiant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEtudiant;

    private String nomEtudiant;
    private String prenomEtudiant;
    private long cinEtudiant;
    private LocalDate dateNaissance;

    protected Etudiant() {
    }

    public Etudiant(String nomEtudiant, String prenomEtudiant, long cinEtudiant, LocalDate dateNaissance) {
        modifier(nomEtudiant, prenomEtudiant, cinEtudiant, dateNaissance);
    }

    public void modifier(String nomEtudiant, String prenomEtudiant, long cinEtudiant, LocalDate dateNaissance) {
        this.nomEtudiant = nomEtudiant;
        this.prenomEtudiant = prenomEtudiant;
        this.cinEtudiant = cinEtudiant;
        this.dateNaissance = dateNaissance;
    }

    public Long getIdEtudiant() {
        return idEtudiant;
    }

    public String getNomEtudiant() {
        return nomEtudiant;
    }

    public String getPrenomEtudiant() {
        return prenomEtudiant;
    }

    public long getCinEtudiant() {
        return cinEtudiant;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }
}
