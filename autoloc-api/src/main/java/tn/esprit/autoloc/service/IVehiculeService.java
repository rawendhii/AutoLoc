
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Vehicule;
import java.util.List;

public interface IVehiculeService {

    Vehicule create(Vehicule vehicule);

    Vehicule findById(Long id);

    List<Vehicule> findAll();

    Vehicule update(Long id, Vehicule vehicule);

    void deleteById(Long id);

    // Atelier 8

    void affecterEquipement(Long vehiculeId, Long equipementId);

    void desaffecterEquipement(Long vehiculeId, Long equipementId);
}
