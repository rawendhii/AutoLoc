
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;
import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    // CRUD

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO update(
            Long id, VehiculeRequestDTO dto);

    void deleteById(Long id);

    // Atelier 8 : Affectations

    void affecterEquipement(
            Long vehiculeId, Long equipementId);

    void desaffecterEquipement(
            Long vehiculeId, Long equipementId);

    // Atelier 9 : Keywords

    // K1
    List<VehiculeResumeDTO> findByMarque(String marque);

    // K2
    List<VehiculeResumeDTO> findByCategorieAndStatut(
            CategorieVehicule categorie,
            StatutVehicule statut);

    // K3
    List<VehiculeResumeDTO> findByTarifBetween(
            BigDecimal min, BigDecimal max);

    // K4
    List<VehiculeResumeDTO> findByModeleContaining(
            String motCle);

    // K5
    List<VehiculeResumeDTO> findByCategories(
            List<CategorieVehicule> categories);

    // K6
    boolean existsByImmatriculation(String immatriculation);

    // K7
    long countByStatut(StatutVehicule statut);

    // K8
    List<VehiculeResumeDTO> findTop3MoinsChers();

    // K9
    List<VehiculeResumeDTO> findByAgence(Long agenceId);

    // K10
    List<VehiculeResumeDTO> findSansAgence();

    // Atelier 9 : JPQL

    // J1
    List<VehiculeResumeDTO> findByVilleAgence(String ville);

    // J2
    List<VehiculeResumeDTO> findByEquipement(String libelle);

    // J3
    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);

    // J4
    List<VehiculeResumeDTO> findReservesParClient(Long clientId);

    // J5
    List<VehiculeResumeDTO> findJamaisReserves();

    // J6
    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);

    // J7
    VehiculeResponseDTO findByIdAvecEquipements(Long id);

    // J8
    List<NbVehiculesAgenceDTO> compterParAgence();
}
