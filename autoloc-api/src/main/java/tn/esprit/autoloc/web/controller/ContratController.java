
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IContratService;

import java.util.List;

@Tag(
        name = "Contrats",
        description = "Gestion des contrats de location"
)
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    // 1. Lister tous les contrats

    @Operation(summary = "Lister tous les contrats")
    @ApiResponse(responseCode = "200",
            description = "Liste des contrats récupérée")
    @GetMapping
    public List<Contrat> findAll() {
        return contratService.findAll();
    }

    // 2. Consulter un contrat

    @Operation(summary = "Consulter un contrat")
    @ApiResponse(responseCode = "200",
            description = "Contrat trouvé")
    @ApiResponse(responseCode = "404",
            description = "Contrat introuvable")
    @GetMapping("/{id}")
    public Contrat findById(
            @Parameter(description = "Identifiant du contrat")
            @PathVariable Long id) {

        return contratService.findById(id);
    }

    // 3. Créer un contrat

    @Operation(summary = "Créer un nouveau contrat")
    @ApiResponse(responseCode = "201",
            description = "Contrat créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du contrat invalides")
    @ApiResponse(responseCode = "404",
            description = "Réservation introuvable")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat create(@RequestBody Contrat contrat) {

        return contratService.create(contrat);
    }

    // 4. Modifier un contrat

    @Operation(summary = "Modifier un contrat")
    @ApiResponse(responseCode = "200",
            description = "Contrat modifié avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du contrat invalides")
    @ApiResponse(responseCode = "404",
            description = "Contrat introuvable")
    @PutMapping("/{id}")
    public Contrat update(
            @Parameter(description = "Identifiant du contrat")
            @PathVariable Long id,
            @RequestBody Contrat contrat) {

        return contratService.update(id, contrat);
    }

    // 5. Supprimer un contrat

    @Operation(
            summary = "Supprimer un contrat",
            description = "Supprimer le contrat et ses paiements en cascade"
    )
    @ApiResponse(responseCode = "204",
            description = "Contrat et paiements supprimés")
    @ApiResponse(responseCode = "404",
            description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du contrat")
            @PathVariable Long id) {

        contratService.deleteById(id);
    }

    // Atelier 8 : Ajouter un paiement à un contrat

    @Operation(summary = "Ajouter un paiement à un contrat")
    @ApiResponse(responseCode = "201",
            description = "Paiement ajouté avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du paiement invalides")
    @ApiResponse(responseCode = "404",
            description = "Contrat introuvable")
    @PostMapping("/{id}/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat ajouterPaiement(
            @Parameter(description = "Identifiant du contrat")
            @PathVariable Long id,
            @RequestBody Paiement paiement) {

        return contratService.ajouterPaiement(id, paiement);
    }

    // Atelier 8 : Retirer un paiement du contrat

    @Operation(
            summary = "Retirer un paiement du contrat",
            description = "Supprimer le paiement grâce à orphanRemoval"
    )
    @ApiResponse(responseCode = "204",
            description = "Paiement supprimé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Paiement non associé à ce contrat")
    @ApiResponse(responseCode = "404",
            description = "Contrat ou paiement introuvable")
    @DeleteMapping("/{id}/paiements/{paiementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerPaiement(
            @Parameter(description = "Identifiant du contrat")
            @PathVariable Long id,
            @Parameter(description = "Identifiant du paiement")
            @PathVariable Long paiementId) {

        contratService.retirerPaiement(id, paiementId);
    }
}
