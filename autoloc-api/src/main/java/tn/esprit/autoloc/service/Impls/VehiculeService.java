
package tn.esprit.autoloc.service.Impls;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import tn.esprit.autoloc.exception.ResourceNotFoundException;

import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;

import tn.esprit.autoloc.service.IVehiculeService;

import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeResumeDTO;
import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;

import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeService implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    // ======================================
    // CRUD
    // ======================================

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {

        Vehicule vehicule = vehiculeMapper.toEntity(dto);

        verifierVehicule(vehicule);

        if (vehiculeRepository.existsByImmatriculation(
                dto.immatriculation())) {

            throw new IllegalArgumentException(
                    "Cette immatriculation existe déjà");
        }

        Agence agence = rechercherAgence(dto.agenceId());

        agence.addVehicule(vehicule);

        Vehicule enregistre =
                vehiculeRepository.save(vehicule);

        return vehiculeMapper.toDto(enregistre);
    }

    // Consultation optimisée avec JOIN FETCH

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {

        Vehicule vehicule = vehiculeRepository
                .findByIdAvecEquipements(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicule", id));

        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO update(
            Long id, VehiculeRequestDTO dto) {

        Vehicule existant = rechercherVehicule(id);

        Vehicule modification = vehiculeMapper.toEntity(dto);

        verifierVehicule(modification);

        if (!existant.getImmatriculation()
                .equals(dto.immatriculation())
                && vehiculeRepository.existsByImmatriculation(
                dto.immatriculation())) {

            throw new IllegalArgumentException(
                    "Cette immatriculation existe déjà");
        }

        Agence nouvelleAgence =
                rechercherAgence(dto.agenceId());

        existant.setImmatriculation(dto.immatriculation());
        existant.setMarque(dto.marque());
        existant.setModele(dto.modele());
        existant.setCategorie(dto.categorie());
        existant.setTarifJournalier(dto.tarifJournalier());

        Agence ancienneAgence = existant.getAgence();

        if (ancienneAgence == null
                || !ancienneAgence.getIdAgence().equals(
                nouvelleAgence.getIdAgence())) {

            if (ancienneAgence != null) {
                ancienneAgence.removeVehicule(existant);
            }

            nouvelleAgence.addVehicule(existant);
        }

        Vehicule enregistre =
                vehiculeRepository.save(existant);

        return vehiculeMapper.toDto(enregistre);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {

        Vehicule vehicule = rechercherVehicule(id);

        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }

        vehiculeRepository.delete(vehicule);
    }

    // ======================================
    // Atelier 8 : Affectations
    // ======================================

    @Override
    @Transactional
    public void affecterEquipement(
            Long vehiculeId, Long equipementId) {

        Vehicule vehicule =
                rechercherVehicule(vehiculeId);

        Equipement equipement = equipementRepository
                .findById(equipementId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement", equipementId));

        vehicule.addEquipement(equipement);
    }

    @Override
    @Transactional
    public void desaffecterEquipement(
            Long vehiculeId, Long equipementId) {

        Vehicule vehicule =
                rechercherVehicule(vehiculeId);

        Equipement equipement = equipementRepository
                .findById(equipementId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement", equipementId));

        vehicule.removeEquipement(equipement);
    }

    // ======================================
    // Atelier 9 : Keywords K1 à K10
    // ======================================

    // K1 : Recherche par marque

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(
            String marque) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByMarque(marque));
    }

    // K2 : Catégorie et statut

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieAndStatut(
            CategorieVehicule categorie,
            StatutVehicule statut) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByCategorieAndStatut(
                        categorie, statut));
    }

    // K3 : Intervalle de tarif

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifBetween(
            BigDecimal min, BigDecimal max) {

        if (min.compareTo(max) > 0) {

            throw new IllegalArgumentException(
                    "Le tarif minimum doit être inférieur ou égal au maximum");
        }

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository
                        .findByTarifJournalierBetweenOrderByTarifJournalierAsc(
                                min, max));
    }

    // K4 : Recherche par mot-clé

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContaining(
            String motCle) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository
                        .findByModeleContainingIgnoreCase(motCle));
    }

    // K5 : Plusieurs catégories

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategories(
            List<CategorieVehicule> categories) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByCategorieIn(categories));
    }

    // K6 : Vérifier l'immatriculation

    @Override
    @Transactional(readOnly = true)
    public boolean existsByImmatriculation(
            String immatriculation) {

        return vehiculeRepository.existsByImmatriculation(
                immatriculation);
    }

    // K7 : Nombre de véhicules par statut

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {

        return vehiculeRepository.countByStatut(statut);
    }

    // K8 : Les trois véhicules les moins chers

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3MoinsChers() {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository
                        .findTop3ByOrderByTarifJournalierAsc());
    }

    // K9 : Véhicules d'une agence

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgence(
            Long agenceId) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository
                        .findByAgence_IdAgence(agenceId));
    }

    // K10 : Véhicules sans agence

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findSansAgence() {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByAgenceIsNull());
    }

    // ======================================
    // Atelier 9 : JPQL J1 à J8
    // ======================================

    // J1 : Véhicules des agences d'une ville

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByVilleAgence(
            String ville) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByVilleAgence(ville));
    }

    // J2 : Véhicules possédant un équipement donné

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByEquipement(
            String libelle) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findByEquipement(libelle));
    }

    // J3 : Véhicules possédant au moins N équipements

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(
            long n) {

        if (n < 0) {
            throw new IllegalArgumentException(
                    "Le nombre d'équipements ne peut pas être négatif");
        }

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository
                        .findAvecAuMoinsNEquipements(n));
    }

    // J4 : Véhicules réservés par un client

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findReservesParClient(
            Long clientId) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository
                        .findReservesParClient(clientId));
    }

    // J5 : Véhicules jamais réservés

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findJamaisReserves() {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findJamaisReserves());
    }

    // J6 : Véhicules en maintenance à une date

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findEnMaintenanceLe(
            LocalDate date) {

        return vehiculeMapper.toResumeDtoList(
                vehiculeRepository.findEnMaintenanceLe(date));
    }

    // J7 : Véhicule avec agence et équipements

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findByIdAvecEquipements(
            Long id) {

        return findById(id);
    }

    // J8 : Nombre de véhicules par agence

    @Override
    @Transactional(readOnly = true)
    public List<NbVehiculesAgenceDTO> compterParAgence() {

        return vehiculeRepository.compterParAgence();
    }

    // ======================================
    // Méthodes utilitaires
    // ======================================

    private Vehicule rechercherVehicule(Long id) {

        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicule", id));
    }

    private Agence rechercherAgence(Long id) {

        if (id == null) {

            throw new IllegalArgumentException(
                    "L'identifiant de l'agence est obligatoire");
        }

        return agenceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Agence", id));
    }

    private void verifierVehicule(Vehicule vehicule) {

        if (vehicule.getImmatriculation() == null
                || vehicule.getImmatriculation().isBlank()
                || vehicule.getMarque() == null
                || vehicule.getMarque().isBlank()
                || vehicule.getModele() == null
                || vehicule.getModele().isBlank()
                || vehicule.getCategorie() == null
                || vehicule.getStatut() == null) {

            throw new IllegalArgumentException(
                    "Les informations obligatoires du véhicule sont manquantes");
        }

        if (vehicule.getTarifJournalier() == null
                || vehicule.getTarifJournalier().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Le tarif journalier doit être strictement positif");
        }
    }
}
