
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;

@Tag(
        name = "Agences",
        description = "Gestion des agences de location"
)
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    // 1. Lister toutes les agences

    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(responseCode = "200",
            description = "Liste des agences récupérée")
    @GetMapping
    public List<Agence> findAll() {
        return agenceService.findAll();
    }

    // 2. Consulter une agence

    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200",
            description = "Agence trouvée")
    @ApiResponse(responseCode = "404",
            description = "Agence introuvable")
    @GetMapping("/{id}")
    public Agence findById(
            @Parameter(description = "Identifiant de l'agence")
            @PathVariable Long id) {

        return agenceService.findById(id);
    }

    // 3. Créer une agence

    @Operation(summary = "Créer une nouvelle agence")
    @ApiResponse(responseCode = "201",
            description = "Agence créée avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de l'agence invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agence create(@RequestBody Agence agence) {
        return agenceService.create(agence);
    }

    // 4. Modifier une agence

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200",
            description = "Agence modifiée avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de l'agence invalides")
    @ApiResponse(responseCode = "404",
            description = "Agence introuvable")
    @PutMapping("/{id}")
    public Agence update(
            @Parameter(description = "Identifiant de l'agence")
            @PathVariable Long id,
            @RequestBody Agence agence) {

        return agenceService.update(id, agence);
    }

    // 5. Supprimer une agence

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204",
            description = "Agence supprimée avec succès")
    @ApiResponse(responseCode = "404",
            description = "Agence introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'agence")
            @PathVariable Long id) {

        agenceService.deleteById(id);
    }

    // Atelier 8 : Affecter un employé à une agence

    @Operation(summary = "Affecter un employé à une agence")
    @ApiResponse(responseCode = "204",
            description = "Employé affecté avec succès")
    @ApiResponse(responseCode = "400",
            description = "Employé déjà affecté")
    @ApiResponse(responseCode = "404",
            description = "Agence ou employé introuvable")
    @PostMapping("/{agenceId}/employes/{employeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEmploye(
            @Parameter(description = "Identifiant de l'agence")
            @PathVariable Long agenceId,
            @Parameter(description = "Identifiant de l'employé")
            @PathVariable Long employeId) {

        agenceService.affecterEmploye(agenceId, employeId);
    }

    // Atelier 8 : Désaffecter un employé

    @Operation(summary = "Désaffecter un employé d'une agence")
    @ApiResponse(responseCode = "204",
            description = "Employé désaffecté avec succès")
    @ApiResponse(responseCode = "400",
            description = "Employé non affecté à cette agence")
    @ApiResponse(responseCode = "404",
            description = "Agence ou employé introuvable")
    @DeleteMapping("/{agenceId}/employes/{employeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterEmploye(
            @Parameter(description = "Identifiant de l'agence")
            @PathVariable Long agenceId,
            @Parameter(description = "Identifiant de l'employé")
            @PathVariable Long employeId) {

        agenceService.desaffecterEmploye(agenceId, employeId);
        agenceService.desaffecterEmploye(agenceId, employeId);
    }
}
