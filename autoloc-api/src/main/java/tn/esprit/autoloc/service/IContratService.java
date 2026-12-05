
package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;

import java.util.List;

public interface IContratService {

    Contrat create(Contrat contrat);

    Contrat findById(Long id);

    List<Contrat> findAll();

    Contrat update(Long id, Contrat contrat);

    void deleteById(Long id);

    // Atelier 8

    Contrat creerContrat(Long reservationId, Contrat contrat);

    Contrat ajouterPaiement(Long contratId, Paiement paiement);

    void retirerPaiement(Long contratId, Long paiementId);
}
