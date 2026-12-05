
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IContratService;

import java.util.List;

@Tag(
        name = "Réservations",
        description = "Gestion des réservations de véhicules"
)
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;
    private final IContratService contratService;

    // 1. Lister toutes les réservations

    @Operation(summary = "Lister toutes les réservations")
    @ApiResponse(responseCode = "200",
            description = "Liste des réservations récupérée")
    @GetMapping
    public List<Reservation> findAll() {
        return reservationService.findAll();
    }

    // 2. Consulter une réservation

    @Operation(summary = "Consulter une réservation")
    @ApiResponse(responseCode = "200",
            description = "Réservation trouvée")
    @ApiResponse(responseCode = "404",
            description = "Réservation introuvable")
    @GetMapping("/{id}")
    public Reservation findById(
            @Parameter(description = "Identifiant de la réservation")
            @PathVariable Long id) {

        return reservationService.findById(id);
    }

    // 3. Créer une réservation

    @Operation(summary = "Créer une nouvelle réservation")
    @ApiResponse(responseCode = "201",
            description = "Réservation créée avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de la réservation invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation create(
            @RequestBody Reservation reservation) {

        return reservationService.create(reservation);
    }

    // 4. Modifier une réservation

    @Operation(summary = "Modifier une réservation")
    @ApiResponse(responseCode = "200",
            description = "Réservation modifiée avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de la réservation invalides")
    @ApiResponse(responseCode = "404",
            description = "Réservation introuvable")
    @PutMapping("/{id}")
    public Reservation update(
            @Parameter(description = "Identifiant de la réservation")
            @PathVariable Long id,
            @RequestBody Reservation reservation) {

        return reservationService.update(id, reservation);
    }

    // 5. Supprimer une réservation

    @Operation(summary = "Supprimer une réservation")
    @ApiResponse(responseCode = "204",
            description = "Réservation supprimée avec succès")
    @ApiResponse(responseCode = "404",
            description = "Réservation introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de la réservation")
            @PathVariable Long id) {

        reservationService.deleteById(id);
    }

    // Atelier 8 : Créer le contrat d'une réservation

    @Operation(
            summary = "Créer le contrat d'une réservation",
            description = "Créer un contrat avec ses paiements en cascade"
    )
    @ApiResponse(responseCode = "201",
            description = "Contrat créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Contrat déjà existant ou données invalides")
    @ApiResponse(responseCode = "404",
            description = "Réservation introuvable")
    @PostMapping("/{id}/contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat creerContrat(
            @Parameter(description = "Identifiant de la réservation")
            @PathVariable Long id,
            @RequestBody Contrat contrat) {

        return contratService.creerContrat(id, contrat);
    }
}
