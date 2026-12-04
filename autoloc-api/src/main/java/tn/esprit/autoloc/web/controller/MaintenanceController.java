
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;

import java.util.List;

@Tag(
        name = "Maintenances",
        description = "Gestion des maintenances des véhicules"
)
@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;

    // 1. Lister toutes les maintenances
    @Operation(summary = "Lister toutes les maintenances")
    @ApiResponse(responseCode = "200",
            description = "Liste des maintenances récupérée")
    @GetMapping
    public List<Maintenance> findAll() {
        return maintenanceService.findAll();
    }

    // 2. Consulter une maintenance
    @Operation(summary = "Consulter une maintenance")
    @ApiResponse(responseCode = "200",
            description = "Maintenance trouvée")
    @ApiResponse(responseCode = "404",
            description = "Maintenance introuvable")
    @GetMapping("/{id}")
    public Maintenance findById(
            @Parameter(description = "Identifiant de la maintenance")
            @PathVariable Long id) {

        return maintenanceService.findById(id);
    }

    // 3. Créer une maintenance
    @Operation(summary = "Créer une nouvelle maintenance")
    @ApiResponse(responseCode = "201",
            description = "Maintenance créée avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de la maintenance invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance create(@RequestBody Maintenance maintenance) {
        return maintenanceService.create(maintenance);
    }

    // 4. Modifier une maintenance
    @Operation(summary = "Modifier une maintenance existante")
    @ApiResponse(responseCode = "200",
            description = "Maintenance modifiée avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de la maintenance invalides")
    @ApiResponse(responseCode = "404",
            description = "Maintenance introuvable")
    @PutMapping("/{id}")
    public Maintenance update(
            @Parameter(description = "Identifiant de la maintenance")
            @PathVariable Long id,
            @RequestBody Maintenance maintenance) {

        return maintenanceService.update(id, maintenance);
    }

    // 5. Supprimer une maintenance
    @Operation(summary = "Supprimer une maintenance")
    @ApiResponse(responseCode = "204",
            description = "Maintenance supprimée avec succès")
    @ApiResponse(responseCode = "404",
            description = "Maintenance introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de la maintenance")
            @PathVariable Long id) {

        maintenanceService.deleteById(id);
    }
}
