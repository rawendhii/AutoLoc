
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IEmployeService;

import java.util.List;

@Tag(
        name = "Employés",
        description = "Gestion des employés des agences"
)
@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService employeService;

    // 1. Lister tous les employés
    @Operation(summary = "Lister tous les employés")
    @ApiResponse(responseCode = "200",
            description = "Liste des employés récupérée")
    @GetMapping
    public List<Employe> findAll() {
        return employeService.findAll();
    }

    // 2. Consulter un employé
    @Operation(summary = "Consulter un employé")
    @ApiResponse(responseCode = "200",
            description = "Employé trouvé")
    @ApiResponse(responseCode = "404",
            description = "Employé introuvable")
    @GetMapping("/{id}")
    public Employe findById(
            @Parameter(description = "Identifiant de l'employé")
            @PathVariable Long id) {

        return employeService.findById(id);
    }

    // 3. Créer un employé
    @Operation(summary = "Créer un nouvel employé")
    @ApiResponse(responseCode = "201",
            description = "Employé créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de l'employé invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employe create(@RequestBody Employe employe) {
        return employeService.create(employe);
    }

    // 4. Modifier un employé
    @Operation(summary = "Modifier un employé existant")
    @ApiResponse(responseCode = "200",
            description = "Employé modifié avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données de l'employé invalides")
    @ApiResponse(responseCode = "404",
            description = "Employé introuvable")
    @PutMapping("/{id}")
    public Employe update(
            @Parameter(description = "Identifiant de l'employé")
            @PathVariable Long id,
            @RequestBody Employe employe) {

        return employeService.update(id, employe);
    }

    // 5. Supprimer un employé
    @Operation(summary = "Supprimer un employé")
    @ApiResponse(responseCode = "204",
            description = "Employé supprimé avec succès")
    @ApiResponse(responseCode = "404",
            description = "Employé introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'employé")
            @PathVariable Long id) {

        employeService.deleteById(id);
    }
}
