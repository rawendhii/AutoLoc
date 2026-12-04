
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.service.IEquipementService;

import java.util.List;

@Tag(
        name = "Equipements",
        description = "Gestion des équipements des véhicules"
)
@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
public class EquipementController {

    private final IEquipementService equipementService;

    // 1. Lister tous les équipements
    @Operation(summary = "Lister tous les équipements")
    @ApiResponse(responseCode = "200",
            description = "Liste des équipements récupérée")
    @GetMapping
    public List<Equipement> findAll() {
        return equipementService.findAll();
    }

    // 2. Consulter un équipement
    @Operation(summary = "Consulter un équipement")
    @ApiResponse(responseCode = "200",
            description = "Equipement trouvé")
    @ApiResponse(responseCode = "404",
            description = "Equipement introuvable")
    @GetMapping("/{id}")
    public Equipement findById(
            @Parameter(description = "Identifiant de l'équipement")
            @PathVariable Long id) {

        return equipementService.findById(id);
    }

    // 3. Créer un équipement
    @Operation(summary = "Créer un nouvel équipement")
    @ApiResponse(responseCode = "201",
            description = "Equipement créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de l'équipement invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipement create(@RequestBody Equipement equipement) {
        return equipementService.create(equipement);
    }

    // 4. Modifier un équipement
    @Operation(summary = "Modifier un équipement existant")
    @ApiResponse(responseCode = "200",
            description = "Equipement modifié avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de l'équipement invalides")
    @ApiResponse(responseCode = "404",
            description = "Equipement introuvable")
    @PutMapping("/{id}")
    public Equipement update(
            @Parameter(description = "Identifiant de l'équipement")
            @PathVariable Long id,
            @RequestBody Equipement equipement) {

        return equipementService.update(id, equipement);
    }

    // 5. Supprimer un équipement
    @Operation(summary = "Supprimer un équipement")
    @ApiResponse(responseCode = "204",
            description = "Equipement supprimé avec succès")
    @ApiResponse(responseCode = "404",
            description = "Equipement introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'équipement")
            @PathVariable Long id) {

        equipementService.deleteById(id);
    }
}
