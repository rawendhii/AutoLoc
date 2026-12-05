
# Atelier 8 — Affectation, désaffectation et cascade

## A. Tableau récapitulatif des relations JPA

Dans cet atelier, nous avons ajouté les opérations
d'affectation et de désaffectation entre les entités
de notre application AutoLoc.

Nous avons traité les quatre relations obligatoires.

| Relation | Type | Côté propriétaire | mappedBy | Cascade | orphanRemoval | Fetch |
|---|---|---|---|---|---|---|
| Agence - Employe | OneToMany / ManyToOne | Employe | agence | Aucune | false | LAZY |
| Vehicule - Equipement | ManyToMany | Vehicule | equipements | Aucune | false | LAZY |
| Reservation - Contrat | OneToOne | Contrat | reservation | ALL côté Reservation | false | LAZY |
| Contrat - Paiement | OneToMany / ManyToOne | Paiement | contrat | ALL côté Contrat | true | LAZY |

### 1. Relation Agence - Employe

Une agence peut contenir plusieurs employés.

Un employé peut appartenir à une seule agence.

Nous avons ajouté les méthodes suivantes
dans Agence.java :

- addEmploye(Employe employe)
- removeEmploye(Employe employe)

Ces méthodes permettent de synchroniser
les deux côtés de la relation.

Lors de la désaffectation, l'employé
n'est pas supprimé de la base de données.

Son attribut agence devient null.

### 2. Relation Vehicule - Equipement

Un véhicule peut posséder plusieurs équipements.

Un équipement peut être associé
à plusieurs véhicules.

Nous avons ajouté dans Vehicule.java :

- addEquipement(Equipement equipement)
- removeEquipement(Equipement equipement)

La relation est représentée en base
par la table de jointure vehicule_equipement.

Cette table contient :

- id_vehicule
- id_equipement

La désaffectation supprime uniquement
le lien entre le véhicule et l'équipement.

### 3. Relation Reservation - Contrat

Une réservation peut posséder un seul contrat.

Nous avons ajouté dans Reservation.java :

- addContrat(Contrat contrat)
- removeContrat()

La création d'un deuxième contrat
pour la même réservation est interdite.

Le côté propriétaire est Contrat,
car il porte la clé étrangère.

### 4. Relation Contrat - Paiement

Un contrat peut contenir plusieurs paiements.

Un paiement appartient à un contrat.

Nous avons conservé :

cascade = CascadeType.ALL
orphanRemoval = true
fetch = FetchType.LAZY

Nous avons ajouté :

- addPaiement(Paiement paiement)
- removePaiement(Paiement paiement)

Grâce à la cascade, les paiements peuvent
être enregistrés avec leur contrat.

Grâce à orphanRemoval, un paiement retiré
du contrat est supprimé de la base de données.

### 5. Transactions Spring

Nous avons utilisé @Transactional
dans la couche Service pour les opérations
d'affectation et de désaffectation.

Les méthodes de lecture utilisent :

@Transactional(readOnly = true)

Hibernate détecte automatiquement les modifications
des entités gérées pendant la transaction.

Ce mécanisme est appelé Dirty Checking.


## B. Validation avec Swagger UI

Nous avons utilisé Swagger UI pour tester
les nouvelles opérations de notre API REST.

Adresse :

http://localhost:8081/api/swagger-ui/index.html

### 1. Tableau des nouveaux endpoints

| Méthode | Route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|
| POST | /api/agences/{agenceId}/employes/{employeId} | affecterEmploye() | 204 | 400, 404 |
| DELETE | /api/agences/{agenceId}/employes/{employeId} | desaffecterEmploye() | 204 | 400, 404 |
| POST | /api/vehicules/{id}/equipements/{equipementId} | affecterEquipement() | 204 | 400, 404 |
| DELETE | /api/vehicules/{id}/equipements/{equipementId} | desaffecterEquipement() | 204 | 400, 404 |
| POST | /api/reservations/{id}/contrat | creerContrat() | 201 | 400, 404 |
| POST | /api/contrats/{id}/paiements | ajouterPaiement() | 201 | 400, 404 |
| DELETE | /api/contrats/{id}/paiements/{paiementId} | retirerPaiement() | 204 | 400, 404 |

Nous avons ajouté sept nouveaux endpoints.

Notre API contient maintenant 49 endpoints prévus,
contre 42 dans l'Atelier 5.

### 2. Tableau des dix scénarios

| N° | Scénario | Code attendu | Résultat constaté |
|---|---|---|---|
| 1 | Affecter un employé à une agence | 204 | 204 |
| 2 | Affecter deux fois le même employé | 400 | 400 |
| 3 | Désaffecter un employé | 204 | GET 200, agence null |
| 4 | Affecter puis retirer un équipement | 204 | DELETE 204 |
| 5 | Créer un contrat avec trois paiements | 201 | Contrat 6 et paiement 6 retrouvés |
| 6 | Retirer un paiement du contrat | 204 | DELETE 204 puis GET 404 |
| 7 | Créer un deuxième contrat pour une réservation | 400 | Réponse à confirmer par capture |
| 8 | Supprimer un contrat | 204 | DELETE 204 |
| 9 | Créer un contrat avec un paiement invalide | 400 | Réponse à confirmer par capture |
| 10 | Utiliser un identifiant inexistant | 404 | 404 |

Les captures Swagger sont enregistrées
dans le dossier docs/swagger/.

### 3. Scénario 1 : Affectation d'un employé

Requête :

POST /api/agences/1/employes/1

Nous avons obtenu 204 No Content.

L'opération d'affectation a réussi.

La lecture des deux côtés de la relation
reste à documenter.

### 4. Scénario 2 : Double affectation

Nous avons exécuté une deuxième fois
la même requête d'affectation.

Résultat : 400 Bad Request.

Message :

Cet employé appartient déjà à cette agence.

La règle métier empêche la duplication du lien.

### 5. Scénario 3 : Désaffectation d'un employé

Requête :

DELETE /api/agences/1/employes/1

Après la désaffectation, nous avons exécuté :

GET /api/employes/1

Résultat : 200 OK.

L'employé existe toujours avec :

"agence": null

Une deuxième désaffectation a retourné 400,
car l'employé n'était plus affecté.

### 6. Scénario 4 : Vehicule - Equipement

Nous avons utilisé le véhicule 1
et l'équipement 1.

Requêtes :

POST /api/vehicules/1/equipements/1

DELETE /api/vehicules/1/equipements/1

Le retrait de l'équipement a retourné
204 No Content.

Le résultat attendu est la suppression
du lien dans la table de jointure
sans supprimer l'équipement.

### 7. Scénario 5 : Création en cascade

Nous avons préparé un contrat
avec un montant total de 600 DT.

Ce contrat contient trois paiements :

- CARTE : 100 DT.
- VIREMENT : 200 DT.
- ESPECES : 300 DT.

Requête :

POST /api/reservations/1/contrat

La création du contrat et de ses paiements
est réalisée grâce à CascadeType.ALL.

Le contrat 6 et son paiement 6 ont ensuite
été utilisés lors du scénario suivant.

Le code 201 et les trois INSERT de paiements
restent à documenter par les captures et logs.

### 8. Scénario 6 : OrphanRemoval

Nous avons supprimé le paiement 6
du contrat 6.

Requête :

DELETE /api/contrats/6/paiements/6

Résultat : 204 No Content.

Nous avons ensuite exécuté :

GET /api/paiements/6

Résultat : 404 Not Found.

Message :

Paiement introuvable avec l'identifiant 6.

Ce résultat confirme que le paiement
a été supprimé de la base de données.

### 9. Scénario 7 : Double contrat

Nous avons envoyé une requête
pour créer un deuxième contrat
pour la même réservation.

Requête :

POST /api/reservations/1/contrat

Le résultat attendu est 400 Bad Request.

Message prévu :

Cette réservation possède déjà un contrat.

Cette validation permet de respecter
la relation OneToOne.

### 10. Scénario 8 : Suppression en cascade

Requête :

DELETE /api/contrats/6

Résultat obtenu : 204 No Content.

Grâce à CascadeType.ALL, la suppression
du contrat doit supprimer ses paiements associés.

La réservation doit rester dans la base.

La disparition des paiements restants
est à confirmer par les requêtes GET.

### 11. Scénario 9 : Atomicité

Nous avons envoyé une demande de création
d'un contrat avec trois paiements.

Les montants utilisés sont :

- 100 DT.
- 200 DT.
- -300 DT.

Le troisième paiement est invalide.

Requête :

POST /api/reservations/2/contrat

Le résultat attendu est 400 Bad Request.

Message prévu :

Le montant du paiement doit être strictement positif.

Aucun nouveau contrat ni paiement
ne doit être enregistré.

Dans notre implémentation, la validation
est effectuée avant l'enregistrement.

Ce scénario vérifie l'absence attendue
d'enregistrement partiel.

Une comparaison des données avant et après
est nécessaire pour confirmer ce résultat.

### 12. Scénario 10 : Identifiant inexistant

Requête :

POST /api/agences/9999/employes/1

Résultat : 404 Not Found.

Message :

Agence introuvable avec l'identifiant 9999.

ResourceNotFoundException est traitée
par GlobalExceptionHandler.


## C. Requêtes SQL et interprétation

Hibernate génère automatiquement les requêtes SQL
correspondant aux modifications des entités.

Les requêtes suivantes représentent
les opérations SQL attendues.

Les logs exacts de la console IntelliJ
restent à joindre pour les confirmer.

### 1. Scénario 4 : Affectation et désaffectation

Lors de l'affectation, Hibernate ajoute
une ligne dans la table de jointure.

INSERT INTO vehicule_equipement
(id_vehicule, id_equipement)
VALUES (?, ?);

Lors de la désaffectation :

DELETE FROM vehicule_equipement
WHERE id_vehicule = ?
AND id_equipement = ?;

Interprétation :

Seule la relation entre les deux entités
est ajoutée ou supprimée.

Le véhicule et l'équipement restent
dans leurs tables respectives.

### 2. Scénario 5 : Création en cascade

Requête représentative pour le contrat :

INSERT INTO contrat
(date_signature, montant_total, valide, reservation_id_reservation)
VALUES (?, ?, ?, ?);

Requête représentative pour les paiements :

INSERT INTO paiement
(montant, date_paiement, mode_paiement, contrat_id_contrat)
VALUES (?, ?, ?, ?);

La deuxième requête doit être exécutée
pour chacun des trois paiements.

Interprétation :

Hibernate enregistre le contrat
et les paiements associés grâce à la cascade.

Toutes les opérations sont réalisées
dans la même transaction.

### 3. Scénario 6 : OrphanRemoval

Lorsqu'un paiement est retiré
de la collection du contrat :

DELETE FROM paiement
WHERE id_paiement = ?;

Interprétation :

Hibernate détecte que le paiement
n'appartient plus au contrat.

Grâce à orphanRemoval = true,
il supprime automatiquement le paiement.

Nous n'avons pas besoin d'appeler
paiementRepository.delete() directement.

### 4. Scénario 9 : Atomicité et Rollback

Le troisième paiement possède
un montant négatif.

Notre service lève une IllegalArgumentException.

Grâce à @Transactional, une exception
non contrôlée entraîne l'annulation
de la transaction.

Dans notre implémentation, la validation
des paiements intervient avant save().

Nous attendons donc l'absence d'INSERT
du nouveau contrat et de ses paiements.

Pour démontrer un rollback après écriture,
il faudrait également provoquer une exception
après une première écriture dans la transaction.

### Conclusion

La cascade et le Dirty Checking permettent
de simplifier les opérations de persistance.

@Transactional garantit que les opérations
d'une transaction réussissent ensemble
ou sont annulées ensemble en cas d'échec.


## D. Questions de compréhension

### 1. Pourquoi synchroniser les deux côtés d'une relation bidirectionnelle ?

Pour garantir la cohérence entre les objets Java
et les associations enregistrées en base.

Exemple :

agence.getEmployes().add(employe);
employe.setAgence(agence);

Si nous modifions seulement la collection
de l'agence, le côté propriétaire peut
rester inchangé.

Nous utilisons donc des méthodes utilitaires
pour mettre à jour les deux côtés.

### 2. Quelle est la différence entre désaffecter et supprimer ?

Désaffecter signifie retirer la relation
entre deux entités sans supprimer les entités.

Exemple :

Retirer un équipement d'un véhicule.

L'équipement existe toujours dans la base.

Supprimer signifie retirer définitivement
une entité de la base de données.

Dans une composition Contrat - Paiement,
retirer un paiement entraîne sa suppression
grâce à orphanRemoval.

### 3. Que garantit @Transactional ?

@Transactional permet de regrouper plusieurs
opérations dans une seule transaction.

Si toutes les opérations réussissent,
la transaction est validée par un commit.

Si une exception non contrôlée survient,
la transaction est annulée par un rollback.

Cela permet de garantir l'atomicité
et de limiter les incohérences des données.

Nous avons placé cette annotation
dans la couche Service.

### 4. Quel côté possède la relation ManyToMany et quelle table en résulte ?

Dans notre application, Vehicule
est le côté propriétaire.

Il contient l'annotation @JoinTable.

Equipement est le côté inverse,
car il contient :

@ManyToMany(mappedBy = "equipements")

Cette association génère la table
de jointure vehicule_equipement.

Elle contient deux clés étrangères :

- id_vehicule
- id_equipement

Cette table permet de représenter
les associations entre les véhicules
et les équipements.


## E. Observations SonarQube

### 1. Exposition directe des entités JPA

Règle : java:S4684

Cette règle avait déjà été identifiée
dans l'Atelier 5.

Les contrôleurs utilisent directement
les entités JPA avec @RequestBody.

Cette pratique peut provoquer
un risque de Mass Assignment.

Solution envisagée :

Utiliser des DTO pour contrôler
les données reçues par l'API.

État :

Correction reportée au chapitre des DTO.

### 2. Prévention des problèmes de sérialisation

Les associations bidirectionnelles
peuvent provoquer des boucles JSON.

Nous avons utilisé les annotations :

- @JsonIgnore
- @JsonIgnoreProperties
- @JsonManagedReference
- @JsonBackReference

Ces annotations permettent de contrôler
la sérialisation JSON sans supprimer
les associations dans la base de données.

### 3. Séparation des responsabilités

Nous avons placé les opérations métier
dans les Services et non dans les Controllers.

Les modifications des associations
passent par les méthodes utilitaires
des entités.

Les repositories sont injectés
par constructeur avec :

@RequiredArgsConstructor

Les attributs des repositories
sont déclarés private final.

### 4. Compilation Maven

Nous avons exécuté :

./mvnw.cmd clean compile

Résultats obtenus :

- Java 17.
- 54 fichiers Java compilés.
- Durée : 6,463 secondes.
- BUILD SUCCESS.

La compilation s'est terminée sans erreur.

### 5. Analyse SonarQube finale

La compilation a été validée.

Le rapport final SonarQube de l'Atelier 8
reste à relever afin de documenter
les nouvelles anomalies et leurs corrections.

Nous distinguons les améliorations apportées
au code des anomalies réellement signalées
par SonarQube.


## Conclusion générale

Dans cet atelier, nous avons enrichi
notre application AutoLoc avec la gestion
des relations entre les entités JPA.

Nous avons traité les quatre relations
obligatoires du modèle.

Nous avons ajouté des méthodes de synchronisation
pour garantir la cohérence des associations.

Nous avons utilisé @Transactional
pour gérer les transactions dans les Services.

Nous avons également exploité CascadeType.ALL
et orphanRemoval pour gérer le cycle de vie
des paiements associés aux contrats.

Sept nouveaux endpoints REST ont été ajoutés
et documentés avec SpringDoc.

La compilation Maven a été réalisée avec succès.

Les tests Swagger ont permis de vérifier
plusieurs opérations d'affectation,
de désaffectation, de suppression
et de gestion des exceptions.

Les captures complémentaires, les logs SQL
et le rapport SonarQube restent à finaliser.
