package tn.fst.foyer.reservation.entities;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    @Column(unique = true, length = 36)
    private String idAgregat;

    @Column(nullable = false)
    private long idChambre;

    @Column(nullable = false)
    private int anneeUniversitaire;

    @ElementCollection
    @CollectionTable(name = "reservation_etudiant", joinColumns = @JoinColumn(name = "id_reservation"))
    @Column(name = "id_etudiant", nullable = false)
    private Set<Long> idsEtudiants = new HashSet<>();

    protected Reservation() {
    }

    public Reservation(UUID idAgregat, long idChambre, int anneeUniversitaire, Set<Long> idsEtudiants) {
        this.idAgregat = idAgregat.toString();
        this.idChambre = idChambre;
        this.anneeUniversitaire = anneeUniversitaire;
        this.idsEtudiants.addAll(idsEtudiants);
    }

    public Long getIdReservation() {
        return idReservation;
    }

    public long getIdChambre() {
        return idChambre;
    }

    public int getAnneeUniversitaire() {
        return anneeUniversitaire;
    }

    public Set<Long> getIdsEtudiants() {
        return Set.copyOf(idsEtudiants);
    }
}
