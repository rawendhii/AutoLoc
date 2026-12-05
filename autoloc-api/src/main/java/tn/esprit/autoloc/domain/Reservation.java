
package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "reservation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long idReservation;

    LocalDate dateDebut;

    LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    StatutReservation statut;

    @ManyToOne(fetch = FetchType.LAZY)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    private Vehicule vehicule;

    @OneToOne(
            mappedBy = "reservation",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    @JsonIgnore
    private Contrat contrat;

    // Affecter un contrat à une réservation
    public void addContrat(Contrat nouveauContrat) {

        if (nouveauContrat == null) {
            throw new IllegalArgumentException(
                    "Le contrat est obligatoire");
        }

        if (this.contrat != null) {
            throw new IllegalArgumentException(
                    "Cette réservation possède déjà un contrat");
        }

        if (nouveauContrat.getReservation() != null) {
            throw new IllegalArgumentException(
                    "Ce contrat appartient déjà à une réservation");
        }

        this.contrat = nouveauContrat;
        nouveauContrat.setReservation(this);
    }

    // Retirer le lien avec le contrat
    public void removeContrat() {

        if (this.contrat == null) {
            throw new IllegalArgumentException(
                    "Cette réservation ne possède aucun contrat");
        }

        Contrat ancienContrat = this.contrat;

        this.contrat = null;
        ancienContrat.setReservation(null);
    }
}
