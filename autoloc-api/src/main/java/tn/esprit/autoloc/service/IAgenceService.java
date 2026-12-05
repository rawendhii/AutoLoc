
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import java.util.List;

public interface IAgenceService {

    Agence create(Agence agence);

    Agence findById(Long id);

    List<Agence> findAll();

    Agence update(Long id, Agence agence);

    void deleteById(Long id);

    // Atelier 8

    void affecterEmploye(Long agenceId, Long employeId);

    void desaffecterEmploye(Long agenceId, Long employeId);
}
