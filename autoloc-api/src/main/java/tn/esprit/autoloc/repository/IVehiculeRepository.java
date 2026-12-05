
package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;

import tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IVehiculeRepository
        extends JpaRepository<Vehicule, Long> {

    // ======================================
    // Atelier 9 : KEYWORDS K1 à K10
    // ======================================

    // K1 : Véhicules d'une marque

    List<Vehicule> findByMarque(String marque);


    // K2 : Catégorie et statut

    List<Vehicule> findByCategorieAndStatut(
            CategorieVehicule categorie,
            StatutVehicule statut);


    // K3 : Intervalle de tarif avec tri croissant

    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(
            BigDecimal min,
            BigDecimal max);


    // K4 : Recherche par mot-clé dans le modèle

    List<Vehicule> findByModeleContainingIgnoreCase(
            String motCle);


    // K5 : Plusieurs catégories

    List<Vehicule> findByCategorieIn(
            List<CategorieVehicule> categories);


    // K6 : Vérifier l'existence d'une immatriculation

    boolean existsByImmatriculation(
            String immatriculation);


    // K7 : Nombre de véhicules par statut

    long countByStatut(StatutVehicule statut);


    // K8 : Les trois véhicules les moins chers

    List<Vehicule> findTop3ByOrderByTarifJournalierAsc();


    // K9 : Véhicules d'une agence

    List<Vehicule> findByAgence_IdAgence(Long agenceId);


    // K10 : Véhicules sans agence

    List<Vehicule> findByAgenceIsNull();


    // ======================================
    // Atelier 9 : JPQL J1 à J8
    // ======================================

    // J1 : Véhicules des agences d'une ville

    @Query("""
            SELECT v FROM Vehicule v
            JOIN v.agence a
            WHERE a.ville = :ville
            """)
    List<Vehicule> findByVilleAgence(
            @Param("ville") String ville);


    // J2 : Véhicules possédant un équipement donné

    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            JOIN v.equipements e
            WHERE e.libelle = :libelle
            """)
    List<Vehicule> findByEquipement(
            @Param("libelle") String libelle);


    // J3 : Véhicules possédant au moins N équipements

    @Query("""
            SELECT v FROM Vehicule v
            LEFT JOIN v.equipements e
            GROUP BY v
            HAVING COUNT(e) >= :n
            """)
    List<Vehicule> findAvecAuMoinsNEquipements(
            @Param("n") long n);


    // J4 : Véhicules déjà réservés par un client

    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            JOIN v.reservations r
            JOIN r.client c
            WHERE c.idClient = :clientId
            """)
    List<Vehicule> findReservesParClient(
            @Param("clientId") Long clientId);


    // J5 : Véhicules jamais réservés

    @Query("""
            SELECT v FROM Vehicule v
            LEFT JOIN v.reservations r
            WHERE r.idReservation IS NULL
            """)
    List<Vehicule> findJamaisReserves();


    // J6 : Véhicules en maintenance à une date donnée

    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            JOIN v.maintenances m
            WHERE :date BETWEEN m.dateDebut AND m.dateFin
            """)
    List<Vehicule> findEnMaintenanceLe(
            @Param("date") LocalDate date);


    // J7 : Charger le véhicule, son agence et ses équipements

    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            LEFT JOIN FETCH v.agence
            LEFT JOIN FETCH v.equipements
            WHERE v.idVehicule = :id
            """)
    Optional<Vehicule> findByIdAvecEquipements(
            @Param("id") Long id);


    // J8 : Nombre de véhicules par agence

    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.NbVehiculesAgenceDTO(
                a.nom, COUNT(v)
            )
            FROM Agence a
            LEFT JOIN a.vehicules v
            GROUP BY a.idAgence, a.nom
            """)
    List<NbVehiculesAgenceDTO> compterParAgence();
}
