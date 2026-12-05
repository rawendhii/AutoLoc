
package tn.esprit.autoloc.service.Impls;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeService implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;

    @Override
    @Transactional
    public Vehicule create(Vehicule vehicule) {

        if (vehicule.getIdVehicule() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau véhicule ne doit pas avoir d'identifiant");
        }

        verifierVehicule(vehicule);

        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findById(Long id) {

        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    @Transactional
    public Vehicule update(Long id, Vehicule vehicule) {

        Vehicule existant = findById(id);

        verifierVehicule(vehicule);

        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());

        return vehiculeRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {

        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }

        vehiculeRepository.deleteById(id);
    }

    // Atelier 8 : Affectation d'un équipement

    @Override
    @Transactional
    public void affecterEquipement(
            Long vehiculeId, Long equipementId) {

        Vehicule vehicule = findById(vehiculeId);

        Equipement equipement = equipementRepository
                .findById(equipementId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement", equipementId));

        vehicule.addEquipement(equipement);
    }

    // Atelier 8 : Désaffectation d'un équipement

    @Override
    @Transactional
    public void desaffecterEquipement(
            Long vehiculeId, Long equipementId) {

        Vehicule vehicule = findById(vehiculeId);

        Equipement equipement = equipementRepository
                .findById(equipementId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement", equipementId));

        vehicule.removeEquipement(equipement);
    }

    // Validation métier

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
                || vehicule.getTarifJournalier().signum() < 0) {

            throw new IllegalArgumentException(
                    "Le tarif journalier doit être renseigné et positif ou nul");
        }
    }
}
