package tn.fst.foyer.hebergement.services;

import org.springframework.dao.DataIntegrityViolationException;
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

    @Transactional
    public FoyerResponse modifierFoyer(long id, FoyerRequest request) {
        Foyer foyer = trouverFoyer(id);
        foyer.modifier(request.nomFoyer(), request.capaciteFoyer());
        return toResponse(foyer);
    }

    @Transactional
    public void supprimerFoyer(long id) {
        Foyer foyer = trouverFoyer(id);
        if (blocRepository.existsByFoyerIdFoyer(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce foyer contient encore des blocs");
        }
        try {
            foyerRepository.delete(foyer);
            foyerRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce foyer contient encore des blocs", exception);
        }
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

    @Transactional
    public BlocResponse modifierBloc(long id, BlocRequest request) {
        Bloc bloc = trouverBloc(id);
        bloc.modifier(request.nomBloc(), request.capaciteBloc(), trouverFoyer(request.idFoyer()));
        return toResponse(bloc);
    }

    @Transactional
    public void supprimerBloc(long id) {
        Bloc bloc = trouverBloc(id);
        if (chambreRepository.existsByBlocIdBloc(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce bloc contient encore des chambres");
        }
        try {
            blocRepository.delete(bloc);
            blocRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce bloc contient encore des chambres", exception);
        }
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

    @Transactional
    public ChambreResponse modifierChambre(long id, ChambreRequest request) {
        Chambre chambre = trouverChambre(id);
        chambre.modifier(request.numeroChambre(), request.typeChambre(), trouverBloc(request.idBloc()));
        return toResponse(chambre);
    }

    @Transactional
    public void supprimerChambre(long id) {
        Chambre chambre = trouverChambre(id);
        chambreRepository.delete(chambre);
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
