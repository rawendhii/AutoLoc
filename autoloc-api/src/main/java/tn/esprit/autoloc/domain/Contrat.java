
package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "contrat")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Contrat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idContrat;

    private LocalDate dateSignature;

    private BigDecimal montantTotal;

    private boolean valide;

    @OneToMany(
            mappedBy = "contrat",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonManagedReference("contrat-paiements")
    private List<Paiement> paiements = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY)
    private Reservation reservation;

    // Ajouter un paiement au contrat
    public void addPaiement(Paiement paiement) {

        if (paiement == null) {
            throw new IllegalArgumentException(
                    "Le paiement est obligatoire");
        }

        if (paiements.contains(paiement)) {
            throw new IllegalArgumentException(
                    "Ce paiement appartient déjà au contrat");
        }

        if (paiement.getContrat() != null
                && paiement.getContrat() != this) {

            throw new IllegalArgumentException(
                    "Ce paiement appartient à un autre contrat");
        }

        paiements.add(paiement);
        paiement.setContrat(this);
    }

    // Retirer un paiement du contrat
    public void removePaiement(Paiement paiement) {

        if (!paiements.remove(paiement)) {
            throw new IllegalArgumentException(
                    "Ce paiement n'appartient pas au contrat");
        }

        paiement.setContrat(null);
    }
}
