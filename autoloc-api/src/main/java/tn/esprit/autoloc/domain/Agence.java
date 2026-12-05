
package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.*;
import lombok.*;

@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(name = "agence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long idAgence;

    String nom;
    String ville;
    String adresse;
    String telephone;

    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Vehicule> vehicules = new ArrayList<>();

    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    private List<Employe> employes = new ArrayList<>();

    // Affecter un employé à l'agence
    public void addEmploye(Employe employe) {

        if (employes.contains(employe)) {
            throw new IllegalArgumentException(
                    "Cet employé appartient déjà à cette agence");
        }

        if (employe.getAgence() != null) {
            throw new IllegalArgumentException(
                    "Cet employé appartient déjà à une agence");
        }

        employes.add(employe);
        employe.setAgence(this);
    }

    // Désaffecter un employé de l'agence
    public void removeEmploye(Employe employe) {

        if (!employes.remove(employe)) {
            throw new IllegalArgumentException(
                    "Cet employé n'appartient pas à cette agence");
        }

        employe.setAgence(null);
    }

    public void addVehicule(Vehicule vehicule) {

        if (!vehicules.contains(vehicule)) {
            vehicules.add(vehicule);
        }

        vehicule.setAgence(this);
    }

    public void removeVehicule(Vehicule vehicule) {

        if (vehicules.remove(vehicule)) {
            vehicule.setAgence(null);
        }
    }

}
