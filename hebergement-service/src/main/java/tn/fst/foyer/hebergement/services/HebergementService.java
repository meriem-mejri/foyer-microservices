package tn.fst.foyer.hebergement.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.fst.foyer.hebergement.dto.FoyerRequest;
import tn.fst.foyer.hebergement.dto.FoyerResponse;
import tn.fst.foyer.hebergement.dto.BlocRequest;
import tn.fst.foyer.hebergement.dto.BlocResponse;
import tn.fst.foyer.hebergement.dto.ChambreRequest;
import tn.fst.foyer.hebergement.dto.ChambreResponse;
import tn.fst.foyer.hebergement.entities.Foyer;
import tn.fst.foyer.hebergement.entities.Bloc;
import tn.fst.foyer.hebergement.entities.Chambre;
import tn.fst.foyer.hebergement.repositories.FoyerRepository;
import tn.fst.foyer.hebergement.repositories.BlocRepository;
import tn.fst.foyer.hebergement.repositories.ChambreRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class HebergementService {
    private final FoyerRepository foyerRepository;
    private final BlocRepository blocRepository;
    private final ChambreRepository chambreRepository;

    public HebergementService(FoyerRepository foyerRepository, BlocRepository blocRepository,
                              ChambreRepository chambreRepository) {
        this.foyerRepository = foyerRepository;
        this.blocRepository = blocRepository;
        this.chambreRepository = chambreRepository;
    }

    @Transactional
    public FoyerResponse creerFoyer(FoyerRequest request) {
        Foyer foyer = new Foyer(request.nomFoyer(), request.capaciteFoyer());
        return toResponse(foyerRepository.save(foyer));
    }

    public FoyerResponse consulterFoyer(long id) {
        return toResponse(trouverFoyer(id));
    }

    public List<FoyerResponse> listerFoyers() {
        return foyerRepository.findAll().stream().map(HebergementService::toResponse).toList();
    }

    private Foyer trouverFoyer(long id) {
        return foyerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Foyer introuvable"));
    }

    private static FoyerResponse toResponse(Foyer foyer) {
        return new FoyerResponse(foyer.getIdFoyer(),
                foyer.getNomFoyer(),
                foyer.getCapaciteFoyer());
    }

    @Transactional
    public BlocResponse creerBloc(BlocRequest request) {
        Foyer foyer = trouverFoyer(request.idFoyer());
        Bloc bloc = new Bloc(request.nomBloc(), request.capaciteBloc(), foyer);
        return toResponse(blocRepository.save(bloc));
    }

    public BlocResponse consulterBloc(long id) {
        return toResponse(trouverBloc(id));
    }

    public List<BlocResponse> listerBlocs() {
        return blocRepository.findAll().stream().map(HebergementService::toResponse).toList();
    }

    private Bloc trouverBloc(long id) {
        return blocRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloc introuvable"));
    }

    private static BlocResponse toResponse(Bloc bloc) {
        return new BlocResponse(bloc.getIdBloc(),
                bloc.getNomBloc(),
                bloc.getCapaciteBloc(),
                bloc.getFoyer().getIdFoyer());
    }

    @Transactional
    public ChambreResponse creerChambre(ChambreRequest request) {
        Bloc bloc = trouverBloc(request.idBloc());
        Chambre chambre = new Chambre(request.numeroChambre(), request.typeChambre(), bloc);
        return toResponse(chambreRepository.save(chambre));
    }

    public ChambreResponse consulterChambre(long id) {
        return toResponse(trouverChambre(id));
    }

    public List<ChambreResponse> listerChambres() {
        return chambreRepository.findAll().stream().map(HebergementService::toResponse).toList();
    }

    private Chambre trouverChambre(long id) {
        return chambreRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chambre introuvable"));
    }

    private static ChambreResponse toResponse(Chambre chambre) {
        return new ChambreResponse(chambre.getIdChambre(),
                chambre.getNumeroChambre(),
                chambre.getTypeChambre(),
                chambre.getBloc().getIdBloc(),
                chambre.getBloc().getFoyer().getIdFoyer());
    }
}
