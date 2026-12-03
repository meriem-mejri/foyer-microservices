package tn.fst.foyer.hebergement.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import tn.fst.foyer.hebergement.entities.enumerations.TypeChambre;

@Entity
public class Chambre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idChambre;

    private Long numeroChambre;
    @Enumerated(EnumType.STRING)
    private TypeChambre typeChambre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bloc_id", nullable = false)
    private Bloc bloc;

    protected Chambre() {
    }

    public Chambre(Long numeroChambre, TypeChambre typeChambre, Bloc bloc) {
        modifier(numeroChambre, typeChambre, bloc);
    }

    public void modifier(Long numeroChambre, TypeChambre typeChambre, Bloc bloc) {
        this.numeroChambre = numeroChambre;
        this.typeChambre = typeChambre;
        this.bloc = bloc;
    }


    public Long getIdChambre() {
        return idChambre;
    }

    public Long getNumeroChambre() {
        return numeroChambre;
    }

    public TypeChambre getTypeChambre() {
        return typeChambre;
    }

    public Bloc getBloc() {
        return bloc;
    }
}
