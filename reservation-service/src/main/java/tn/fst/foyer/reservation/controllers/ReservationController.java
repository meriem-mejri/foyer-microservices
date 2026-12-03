package tn.fst.foyer.reservation.controllers;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.foyer.reservation.dto.ReservationRequest;
import tn.fst.foyer.reservation.dto.ReservationResponse;
import tn.fst.foyer.reservation.services.ReservationService;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> creer(@Valid @RequestBody ReservationRequest request) {
        UUID idAgregat = reservationService.demanderCreation(request);
        return reservationService.attendreProjection(idAgregat)
                .map(reservation -> ResponseEntity.created(uriReservation(reservation.idReservation()))
                        .body(reservation))
                .orElseGet(() -> ResponseEntity.accepted()
                        .location(ServletUriComponentsBuilder.fromCurrentRequestUri()
                                .path("/projection/{idAgregat}").buildAndExpand(idAgregat).toUri())
                        .build());
    }

    @GetMapping("/projection/{idAgregat}")
    public ResponseEntity<ReservationResponse> consulterProjection(@PathVariable("idAgregat") UUID idAgregat) {
        return reservationService.consulterProjection(idAgregat)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private URI uriReservation(long id) {
        return ServletUriComponentsBuilder.fromCurrentRequestUri().path("/{id}").buildAndExpand(id).toUri();
    }

    @GetMapping("/{id}")
    public ReservationResponse consulter(@PathVariable("id") long id) {
        return reservationService.consulter(id);
    }

    @GetMapping
    public List<ReservationResponse> lister() {
        return reservationService.lister();
    }
}
