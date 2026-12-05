
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;

import tn.esprit.autoloc.exception.ResourceNotFoundException;

import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IPaiementRepository paiementRepository;
    private final IReservationRepository reservationRepository;

    // 1. Créer un contrat

    @Override
    @Transactional
    public Contrat create(Contrat contrat) {

        if (contrat.getReservation() != null) {

            Long reservationId =
                    contrat.getReservation().getIdReservation();

            if (reservationId == null) {
                throw new IllegalArgumentException(
                        "L'identifiant de la réservation est obligatoire");
            }

            return creerContrat(reservationId, contrat);
        }

        Contrat nouveau = preparerContrat(contrat);

        return contratRepository.save(nouveau);
    }

    // 2. Lister les contrats

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    // 3. Rechercher un contrat

    @Override
    @Transactional(readOnly = true)
    public Contrat findById(Long id) {

        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id));
    }

    // 4. Modifier un contrat

    @Override
    @Transactional
    public Contrat update(Long id, Contrat contrat) {

        Contrat existant = findById(id);

        verifierMontantContrat(contrat);

        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.isValide());

        return contratRepository.save(existant);
    }

    // 5. Supprimer un contrat

    @Override
    @Transactional
    public void deleteById(Long id) {

        Contrat contrat = findById(id);

        if (contrat.getReservation() != null) {
            contrat.getReservation().removeContrat();
        }

        contratRepository.delete(contrat);
    }

    // Atelier 8 : Créer le contrat d'une réservation

    @Override
    @Transactional
    public Contrat creerContrat(
            Long reservationId, Contrat contrat) {

        Reservation reservation = reservationRepository
                .findById(reservationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reservation", reservationId));

        if (reservation.getContrat() != null) {
            throw new IllegalArgumentException(
                    "Cette réservation possède déjà un contrat");
        }

        if (contrat.getReservation() != null
                && !reservationId.equals(
                contrat.getReservation().getIdReservation())) {

            throw new IllegalArgumentException(
                    "La réservation du contrat est incorrecte");
        }

        Contrat nouveau = preparerContrat(contrat);

        reservation.addContrat(nouveau);

        return contratRepository.save(nouveau);
    }

    // Atelier 8 : Ajouter un paiement

    @Override
    @Transactional
    public Contrat ajouterPaiement(
            Long contratId, Paiement paiement) {

        Contrat contrat = findById(contratId);

        Paiement nouveau = preparerPaiement(paiement);

        contrat.addPaiement(nouveau);

        return contratRepository.save(contrat);
    }

    // Atelier 8 : Retirer un paiement

    @Override
    @Transactional
    public void retirerPaiement(
            Long contratId, Long paiementId) {

        Contrat contrat = findById(contratId);

        Paiement paiement = paiementRepository
                .findById(paiementId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paiement", paiementId));

        if (paiement.getContrat() == null
                || !contratId.equals(
                paiement.getContrat().getIdContrat())) {

            throw new IllegalArgumentException(
                    "Ce paiement n'appartient pas à ce contrat");
        }

        contrat.removePaiement(paiement);
    }

    // Préparer un nouveau contrat avec ses paiements

    private Contrat preparerContrat(Contrat contrat) {

        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant");
        }

        verifierMontantContrat(contrat);

        Contrat nouveau = new Contrat();

        nouveau.setDateSignature(contrat.getDateSignature());
        nouveau.setMontantTotal(contrat.getMontantTotal());
        nouveau.setValide(contrat.isValide());

        if (contrat.getPaiements() != null) {

            for (Paiement paiement : contrat.getPaiements()) {

                Paiement nouveauPaiement =
                        preparerPaiement(paiement);

                nouveau.addPaiement(nouveauPaiement);
            }
        }

        return nouveau;
    }

    // Préparer un nouveau paiement

    private Paiement preparerPaiement(Paiement paiement) {

        verifierPaiement(paiement);

        Paiement nouveau = new Paiement();

        nouveau.setMontant(paiement.getMontant());
        nouveau.setDatePaiement(paiement.getDatePaiement());
        nouveau.setModePaiement(paiement.getModePaiement());

        return nouveau;
    }

    // Validation du contrat

    private void verifierMontantContrat(Contrat contrat) {

        if (contrat.getMontantTotal() != null
                && contrat.getMontantTotal()
                .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Le montant total ne peut pas être négatif");
        }
    }

    // Validation du paiement

    private void verifierPaiement(Paiement paiement) {

        if (paiement == null) {
            throw new IllegalArgumentException(
                    "Le paiement est obligatoire");
        }

        if (paiement.getIdPaiement() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau paiement ne doit pas avoir d'identifiant");
        }

        if (paiement.getMontant() == null
                || paiement.getMontant()
                .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Le montant du paiement doit être strictement positif");
        }

        if (paiement.getModePaiement() == null) {
            throw new IllegalArgumentException(
                    "Le mode de paiement est obligatoire");
        }

        if (paiement.getDatePaiement() == null) {
            throw new IllegalArgumentException(
                    "La date du paiement est obligatoire");
        }
    }
}
