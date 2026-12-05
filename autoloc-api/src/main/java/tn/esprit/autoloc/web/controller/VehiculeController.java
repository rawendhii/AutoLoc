
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import tn.esprit.autoloc.service.IVehiculeService;

import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;
import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(
        name = "Véhicules",
        description = "Gestion et recherche des véhicules de location"
)
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    // ======================================
    // CRUD
    // ======================================

    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200",
            description = "Liste des véhicules récupérée")
    @GetMapping
    public List<VehiculeResumeDTO> getAllVehicules() {

        return vehiculeService.findAll();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "200",
            description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404",
            description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public VehiculeResponseDTO getVehicule(
            @PathVariable Long id) {

        return vehiculeService.findById(id);
    }

    @Operation(summary = "Créer un nouveau véhicule")
    @ApiResponse(responseCode = "201",
            description = "Véhicule créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données invalides ou immatriculation existante")
    @ApiResponse(responseCode = "404",
            description = "Agence introuvable")
    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> createVehicule(
            @Valid @RequestBody VehiculeRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(vehiculeService.create(dto));
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200",
            description = "Véhicule modifié")
    @ApiResponse(responseCode = "400",
            description = "Données invalides")
    @ApiResponse(responseCode = "404",
            description = "Véhicule ou agence introuvable")
    @PutMapping("/{id}")
    public VehiculeResponseDTO updateVehicule(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeRequestDTO dto) {

        return vehiculeService.update(id, dto);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204",
            description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404",
            description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicule(@PathVariable Long id) {

        vehiculeService.deleteById(id);
    }

    // ======================================
    // Atelier 8 : Affectations
    // ======================================

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "204",
            description = "Équipement affecté")
    @ApiResponse(responseCode = "400",
            description = "Équipement déjà affecté")
    @ApiResponse(responseCode = "404",
            description = "Véhicule ou équipement introuvable")
    @PostMapping("/{id}/equipements/{equipementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterEquipement(
            @PathVariable Long id,
            @PathVariable Long equipementId) {

        vehiculeService.affecterEquipement(id, equipementId);
    }

    @Operation(summary = "Retirer un équipement d'un véhicule")
    @ApiResponse(responseCode = "204",
            description = "Équipement désaffecté")
    @ApiResponse(responseCode = "400",
            description = "Équipement non affecté")
    @ApiResponse(responseCode = "404",
            description = "Véhicule ou équipement introuvable")
    @DeleteMapping("/{id}/equipements/{equipementId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterEquipement(
            @PathVariable Long id,
            @PathVariable Long equipementId) {

        vehiculeService.desaffecterEquipement(id, equipementId);
    }

    // ======================================
    // Atelier 9 : Keywords K1 à K10
    // ======================================

    // K1 : Recherche par marque

    @Operation(summary = "K1 - Rechercher par marque")
    @GetMapping("/recherche/marque/{marque}")
    public List<VehiculeResumeDTO> findByMarque(
            @PathVariable String marque) {

        return vehiculeService.findByMarque(marque);
    }

    // K2 : Catégorie et statut

    @Operation(summary = "K2 - Rechercher par catégorie et statut")
    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(
            @PathVariable CategorieVehicule categorie,
            @PathVariable StatutVehicule statut) {

        return vehiculeService.findByCategorieAndStatut(
                categorie, statut);
    }

    // K3 : Intervalle de tarif

    @Operation(summary = "K3 - Rechercher par intervalle de tarif")
    @GetMapping("/recherche/tarif/{min}/{max}")
    public List<VehiculeResumeDTO> findByTarifBetween(
            @PathVariable BigDecimal min,
            @PathVariable BigDecimal max) {

        return vehiculeService.findByTarifBetween(min, max);
    }

    // K4 : Recherche par mot-clé

    @Operation(summary = "K4 - Rechercher par mot-clé dans le modèle")
    @GetMapping("/recherche/modele/{motCle}")
    public List<VehiculeResumeDTO> findByModeleContaining(
            @PathVariable String motCle) {

        return vehiculeService.findByModeleContaining(motCle);
    }

    // K5 : Plusieurs catégories

    @Operation(summary = "K5 - Rechercher par plusieurs catégories")
    @GetMapping("/recherche/categories/{categories}")
    public List<VehiculeResumeDTO> findByCategories(
            @Parameter(description = "Catégories séparées par des virgules")
            @PathVariable List<CategorieVehicule> categories) {

        return vehiculeService.findByCategories(categories);
    }

    // K6 : Existence d'une immatriculation

    @Operation(summary = "K6 - Vérifier une immatriculation")
    @GetMapping("/recherche/immatriculation/{immatriculation}")
    public boolean existsByImmatriculation(
            @PathVariable String immatriculation) {

        return vehiculeService.existsByImmatriculation(
                immatriculation);
    }

    // K7 : Nombre de véhicules par statut

    @Operation(summary = "K7 - Compter les véhicules par statut")
    @GetMapping("/recherche/count/{statut}")
    public long countByStatut(
            @PathVariable StatutVehicule statut) {

        return vehiculeService.countByStatut(statut);
    }

    // K8 : Les trois véhicules les moins chers

    @Operation(summary = "K8 - Les trois véhicules les moins chers")
    @GetMapping("/recherche/top3")
    public List<VehiculeResumeDTO> findTop3MoinsChers() {

        return vehiculeService.findTop3MoinsChers();
    }

    // K9 : Véhicules d'une agence

    @Operation(summary = "K9 - Rechercher les véhicules d'une agence")
    @GetMapping("/recherche/agence/{agenceId}")
    public List<VehiculeResumeDTO> findByAgence(
            @PathVariable Long agenceId) {

        return vehiculeService.findByAgence(agenceId);
    }

    // K10 : Véhicules sans agence

    @Operation(summary = "K10 - Rechercher les véhicules sans agence")
    @GetMapping("/recherche/sans-agence")
    public List<VehiculeResumeDTO> findSansAgence() {

        return vehiculeService.findSansAgence();
    }

    // ======================================
    // Atelier 9 : JPQL J1 à J8
    // ======================================

    // J1 : Véhicules des agences d'une ville

    @Operation(summary = "J1 - Rechercher les véhicules par ville")
    @GetMapping("/jpql/ville/{ville}")
    public List<VehiculeResumeDTO> findByVilleAgence(
            @PathVariable String ville) {

        return vehiculeService.findByVilleAgence(ville);
    }

    // J2 : Véhicules possédant un équipement

    @Operation(summary = "J2 - Rechercher par équipement")
    @GetMapping("/jpql/equipement/{libelle}")
    public List<VehiculeResumeDTO> findByEquipement(
            @PathVariable String libelle) {

        return vehiculeService.findByEquipement(libelle);
    }

    // J3 : Véhicules ayant au moins N équipements

    @Operation(summary = "J3 - Véhicules ayant au moins N équipements")
    @GetMapping("/jpql/min-equipements/{n}")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(
            @PathVariable long n) {

        return vehiculeService
                .findAvecAuMoinsNEquipements(n);
    }

    // J4 : Véhicules réservés par un client

    @Operation(summary = "J4 - Véhicules réservés par un client")
    @GetMapping("/jpql/client/{clientId}")
    public List<VehiculeResumeDTO> findReservesParClient(
            @PathVariable Long clientId) {

        return vehiculeService
                .findReservesParClient(clientId);
    }

    // J5 : Véhicules jamais réservés

    @Operation(summary = "J5 - Véhicules jamais réservés")
    @GetMapping("/jpql/jamais-reserves")
    public List<VehiculeResumeDTO> findJamaisReserves() {

        return vehiculeService.findJamaisReserves();
    }

    // J6 : Véhicules en maintenance à une date

    @Operation(summary = "J6 - Véhicules en maintenance à une date")
    @GetMapping("/jpql/maintenance/{date}")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(
            @Parameter(description = "Date au format yyyy-MM-dd")
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return vehiculeService.findEnMaintenanceLe(date);
    }

    // J7 : Consultation optimisée avec JOIN FETCH

    @Operation(summary = "J7 - Consulter un véhicule avec JOIN FETCH")
    @ApiResponse(responseCode = "200",
            description = "Véhicule, agence et équipements chargés")
    @ApiResponse(responseCode = "404",
            description = "Véhicule introuvable")
    @GetMapping("/jpql/detail/{id}")
    public VehiculeResponseDTO findByIdAvecEquipements(
            @PathVariable Long id) {

        return vehiculeService.findByIdAvecEquipements(id);
    }

    // J8 : Nombre de véhicules par agence

    @Operation(summary = "J8 - Compter les véhicules par agence")
    @GetMapping("/jpql/statistiques/agences")
    public List<NbVehiculesAgenceDTO> compterParAgence() {

        return vehiculeService.compterParAgence();
    }
}
