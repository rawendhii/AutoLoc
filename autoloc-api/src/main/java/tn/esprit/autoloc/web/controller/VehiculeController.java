
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@Tag(
        name = "Véhicules",
        description = "Gestion des véhicules de location"
)
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    // 1. Lister tous les véhicules

    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200",
            description = "Liste des véhicules récupérée")
    @GetMapping
    public List<Vehicule> getAllVehicules() {
        return vehiculeService.findAll();
    }

    // 2. Consulter un véhicule

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "200",
            description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404",
            description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public Vehicule getVehicule(
            @Parameter(description = "Identifiant du véhicule")
            @PathVariable Long id) {

        return vehiculeService.findById(id);
    }

    // 3. Créer un véhicule

    @Operation(summary = "Créer un nouveau véhicule")
    @ApiResponse(responseCode = "201",
            description = "Véhicule créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du véhicule invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule createVehicule(
            @RequestBody Vehicule vehicule) {

        return vehiculeService.create(vehicule);
    }

    // 4. Modifier un véhicule

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200",
            description = "Véhicule modifié avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du véhicule invalides")
    @ApiResponse(responseCode = "404",
            description = "Véhicule introuvable")
    @PutMapping("/{id}")
    public Vehicule updateVehicule(
            @Parameter(description = "Identifiant du véhicule")
            @PathVariable Long id,
            @RequestBody Vehicule vehicule) {

        return vehiculeService.update(id, vehicule);
    }

    // 5. Supprimer un véhicule

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204",
            description = "Véhicule supprimé avec succès")
    @ApiResponse(responseCode = "404",
            description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicule(
            @Parameter(description = "Identifiant du véhicule")
            @PathVariable Long id) {

        vehiculeService.deleteById(id);
    }

    // Atelier 8 : Affecter un équipement

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "204",
            description = "Equipement affecté avec succès")
    @ApiResponse(responseCode = "400",
            description = "Equipement déjà affecté")
    @ApiResponse(responseCode = "404",
            description = "Véhicule ou équipement introuvable")
    @PostMapping("/{id}/equipements/{equipementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEquipement(
            @Parameter(description = "Identifiant du véhicule")
            @PathVariable Long id,
            @Parameter(description = "Identifiant de l'équipement")
            @PathVariable Long equipementId) {

        vehiculeService.affecterEquipement(id, equipementId);
    }

    // Atelier 8 : Désaffecter un équipement

    @Operation(summary = "Retirer un équipement d'un véhicule")
    @ApiResponse(responseCode = "204",
            description = "Equipement désaffecté avec succès")
    @ApiResponse(responseCode = "400",
            description = "Equipement non affecté à ce véhicule")
    @ApiResponse(responseCode = "404",
            description = "Véhicule ou équipement introuvable")
    @DeleteMapping("/{id}/equipements/{equipementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterEquipement(
            @Parameter(description = "Identifiant du véhicule")
            @PathVariable Long id,
            @Parameter(description = "Identifiant de l'équipement")
            @PathVariable Long equipementId) {

        vehiculeService.desaffecterEquipement(id, equipementId);
    }
}
