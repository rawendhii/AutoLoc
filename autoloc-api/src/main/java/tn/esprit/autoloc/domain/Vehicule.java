
package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "vehicule")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long idVehicule;

    @Column(nullable = false, unique = true, length = 20)
    String immatriculation;

    @Column(nullable = false, length = 50)
    String marque;

    @Column(nullable = false, length = 50)
    String modele;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    CategorieVehicule categorie;

    @Column(nullable = false, precision = 10, scale = 2)
    BigDecimal tarifJournalier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    StatutVehicule statut;

    // Plusieurs véhicules appartiennent à une agence

    @ManyToOne(fetch = FetchType.LAZY)
    Agence agence;

    // Relation ManyToMany avec Equipement

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "vehicule_equipement",
            joinColumns = @JoinColumn(name = "id_vehicule"),
            inverseJoinColumns = @JoinColumn(name = "id_equipement")
    )
    @Builder.Default
    Set<Equipement> equipements = new HashSet<>();

    // Un véhicule peut avoir plusieurs maintenances

    @OneToMany(
            mappedBy = "vehicule",
            cascade = CascadeType.PERSIST,
            fetch = FetchType.LAZY
    )
    @Builder.Default
    @JsonIgnore
    List<Maintenance> maintenances = new ArrayList<>();

    // Atelier 9 : Relation avec Reservation

    @OneToMany(
            mappedBy = "vehicule",
            fetch = FetchType.LAZY
    )
    @Builder.Default
    @JsonIgnore
    List<Reservation> reservations = new ArrayList<>();

    // Affecter un équipement au véhicule

    public void addEquipement(Equipement equipement) {

        if (!equipements.add(equipement)) {
            throw new IllegalArgumentException(
                    "Cet équipement est déjà affecté à ce véhicule");
        }

        equipement.getVehicules().add(this);
    }

    // Désaffecter un équipement du véhicule

    public void removeEquipement(Equipement equipement) {

        if (!equipements.remove(equipement)) {
            throw new IllegalArgumentException(
                    "Cet équipement n'est pas affecté à ce véhicule");
        }

        equipement.getVehicules().remove(this);
    }
}
