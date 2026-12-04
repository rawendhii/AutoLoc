
# Atelier 5 — Spring MVC, API REST et SpringDoc

## A. Tableau récapitulatif des endpoints REST

Dans cet atelier, nous avons créé les contrôleurs REST
pour exposer les fonctionnalités de la couche Service.

Chaque contrôleur utilise une interface Service
injectée par constructeur avec @RequiredArgsConstructor
et private final.

Notre application utilise :
- Port : 8081
- Context path : /api
- Base de données : autoloc_db

### Tableau des endpoints

| Contrôleur | Méthode | Route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|---|
| AgenceController | GET | /api/agences | agenceService.findAll() | 200 | - |
| AgenceController | GET | /api/agences/{id} | agenceService.findById(id) | 200 | 404 |
| AgenceController | POST | /api/agences | agenceService.create() | 201 | 400 |
| AgenceController | PUT | /api/agences/{id} | agenceService.update() | 200 | 400, 404 |
| AgenceController | DELETE | /api/agences/{id} | agenceService.deleteById(id) | 204 | 404 |
| EmployeController | GET | /api/employes | employeService.findAll() | 200 | - |
| EmployeController | GET | /api/employes/{id} | employeService.findById(id) | 200 | 404 |
| EmployeController | POST | /api/employes | employeService.create() | 201 | 400 |
| EmployeController | PUT | /api/employes/{id} | employeService.update() | 200 | 400, 404 |
| EmployeController | DELETE | /api/employes/{id} | employeService.deleteById(id) | 204 | 404 |
| VehiculeController | GET | /api/vehicules | vehiculeService.findAll() | 200 | - |
| VehiculeController | GET | /api/vehicules/{id} | vehiculeService.findById(id) | 200 | 404 |
| VehiculeController | POST | /api/vehicules | vehiculeService.create() | 201 | 400 |
| VehiculeController | PUT | /api/vehicules/{id} | vehiculeService.update() | 200 | 400, 404 |
| VehiculeController | DELETE | /api/vehicules/{id} | vehiculeService.deleteById(id) | 204 | 404 |
| EquipementController | GET | /api/equipements | equipementService.findAll() | 200 | - |
| EquipementController | GET | /api/equipements/{id} | equipementService.findById(id) | 200 | 404 |
| EquipementController | POST | /api/equipements | equipementService.create() | 201 | 400 |
| EquipementController | PUT | /api/equipements/{id} | equipementService.update() | 200 | 400, 404 |
| EquipementController | DELETE | /api/equipements/{id} | equipementService.deleteById(id) | 204 | 404 |
| ClientController | GET | /api/clients | clientService.findAll() | 200 | - |
| ClientController | GET | /api/clients/{id} | clientService.findById(id) | 200 | 404 |
| ClientController | POST | /api/clients | clientService.create() | 201 | 400 |
| ClientController | PUT | /api/clients/{id} | clientService.update() | 200 | 400, 404 |
| ClientController | DELETE | /api/clients/{id} | clientService.deleteById(id) | 204 | 404 |
| ReservationController | GET | /api/reservations | reservationService.findAll() | 200 | - |
| ReservationController | GET | /api/reservations/{id} | reservationService.findById(id) | 200 | 404 |
| ReservationController | POST | /api/reservations | reservationService.create() | 201 | 400 |
| ReservationController | PUT | /api/reservations/{id} | reservationService.update() | 200 | 400, 404 |
| ReservationController | DELETE | /api/reservations/{id} | reservationService.deleteById(id) | 204 | 404 |
| ContratController | GET | /api/contrats | contratService.findAll() | 200 | - |
| ContratController | GET | /api/contrats/{id} | contratService.findById(id) | 200 | 404 |
| ContratController | POST | /api/contrats | contratService.create() | 201 | 400 |
| ContratController | PUT | /api/contrats/{id} | contratService.update() | 200 | 400, 404 |
| ContratController | DELETE | /api/contrats/{id} | contratService.deleteById(id) | 204 | 404 |
| PaiementController | GET | /api/paiements | paiementService.findAll() | 200 | - |
| PaiementController | GET | /api/paiements/{id} | paiementService.findById(id) | 200 | 404 |
| MaintenanceController | GET | /api/maintenances | maintenanceService.findAll() | 200 | - |
| MaintenanceController | GET | /api/maintenances/{id} | maintenanceService.findById(id) | 200 | 404 |
| MaintenanceController | POST | /api/maintenances | maintenanceService.create() | 201 | 400 |
| MaintenanceController | PUT | /api/maintenances/{id} | maintenanceService.update() | 200 | 400, 404 |
| MaintenanceController | DELETE | /api/maintenances/{id} | maintenanceService.deleteById(id) | 204 | 404 |

### Explication des codes HTTP

- 200 OK : opération réussie.
- 201 Created : ressource créée avec succès.
- 204 No Content : suppression réussie sans contenu.
- 400 Bad Request : données invalides.
- 404 Not Found : ressource introuvable.
- 405 Method Not Allowed : méthode HTTP non autorisée.
- 500 Internal Server Error : erreur interne du serveur.

Les codes du tableau correspondent aux réponses
prévues par les contrôleurs et les services.

### Gestion des exceptions

Nous avons utilisé GlobalExceptionHandler pour
centraliser la gestion des exceptions.

ResourceNotFoundException retourne une erreur 404.

IllegalArgumentException retourne une erreur 400.

Les réponses d'erreur contiennent :
- statut
- message
- horodatage

### Conclusion

Nous avons créé neuf contrôleurs REST
avec un total de 42 endpoints.

Les opérations CRUD sont disponibles pour
toutes les entités sauf Paiement.

Le contrôleur Paiement est en lecture seule.


## B. Annotations Jackson et associations JPA

### 1. Problème des relations bidirectionnelles

Jackson permet de convertir les objets Java
en JSON et les données JSON en objets Java.

Lorsqu'une relation est bidirectionnelle,
la conversion en JSON peut provoquer
une boucle infinie.

Exemple :

Contrat contient une liste de paiements.
Chaque paiement contient un contrat.

Jackson peut alors répéter les mêmes objets :

Contrat -> Paiement -> Contrat -> Paiement

Pour éviter ce problème, nous utilisons
les annotations Jackson.

### 2. Association Contrat et Paiement

Dans Contrat.java :

@JsonManagedReference("contrat-paiements")

Cette annotation permet d'afficher
la liste des paiements dans le JSON du contrat.

Dans Paiement.java :

@JsonBackReference("contrat-paiements")

Cette annotation empêche Jackson de répéter
le contrat dans le JSON de chaque paiement.

Elle permet également de rétablir le lien
entre le paiement et son contrat lors de
la désérialisation du parent.

### 3. Association Agence et Vehicule

La solution présentée dans le fascicule
pour Agence.vehicules est @JsonIgnore.

Cette annotation permet d'ignorer
la collection des véhicules dans le JSON
et d'éviter une boucle de sérialisation.

Son utilisation exacte reste à vérifier
dans notre entité Agence.

### 4. Tableau récapitulatif

| Association | Annotation | Justification |
|---|---|---|
| Contrat.paiements | @JsonManagedReference | Afficher les paiements du contrat |
| Paiement.contrat | @JsonBackReference | Éviter la répétition du contrat |
| Agence.vehicules | @JsonIgnore, stratégie du fascicule | Masquer la collection de véhicules |

### 5. Différence entre @JsonBackReference et @JsonIgnore

@JsonBackReference :
Utilisée avec @JsonManagedReference
pour gérer une relation bidirectionnelle.

@JsonIgnore :
Permet d'ignorer directement un attribut
pendant les échanges JSON.

Ces annotations ne suppriment pas
les associations dans la base de données.

### 6. Cascade Contrat et Paiement

Nous avons utilisé CascadeType.ALL
et orphanRemoval = true dans Contrat.

Lors de la création d'un contrat contenant
des paiements, les paiements associés
peuvent être enregistrés automatiquement.

Lors de la suppression du contrat,
les paiements associés sont supprimés.

Nous avons vérifié l'association des paiements
avec leur contrat dans MySQL Workbench.

### Conclusion

Les annotations Jackson permettent
de contrôler les données JSON échangées
entre le client et le serveur.

Elles évitent notamment les problèmes
de récursion dans les associations JPA.


## C. Postman et Swagger

### 1. Postman

Postman est un outil permettant
d'envoyer des requêtes HTTP
et de tester les API REST.

Nous avons créé une collection
nommée AutoLoc-API.

Nous avons également créé
un environnement local.

Variable utilisée :

baseUrl = http://localhost:8081

Exemple de requête :

GET {{baseUrl}}/api/contrats

Postman permet de vérifier :
- Les codes HTTP.
- Les réponses JSON.
- Les données envoyées.
- Les erreurs retournées.
- Le fonctionnement des opérations CRUD.

### 2. Scripts de test Postman

Exemple :

pm.test("Statut 200", function () {
pm.response.to.have.status(200);
});

Ce script vérifie automatiquement
que la réponse HTTP est égale à 200.

Nous avons également utilisé des variables
pour conserver les identifiants générés.

Exemple :

pm.environment.set(
"contratId",
pm.response.json().idContrat
);

Cela permet de réutiliser l'identifiant
dans les prochaines requêtes.

### 3. Exemples de tests réalisés

| Test | Code obtenu |
|---|---|
| Consulter la liste des contrats | 200 |
| Créer un contrat valide | 201 |
| Consulter un contrat inexistant | 404 |
| Créer un contrat avec un identifiant renseigné | 400 |
| Modifier un contrat | 200 |
| Modifier un contrat avec un montant négatif | 400 |
| Supprimer un contrat | 204 |
| Consulter un paiement supprimé par cascade | 404 |
| Consulter la liste des agences | 200 |
| Créer une agence valide | 201 |
| Créer une agence sans nom | 400 |
| Modifier une agence | 200 |
| Supprimer une agence | 204 |
| Consulter une agence supprimée | 404 |

### 4. Swagger et SpringDoc

Swagger UI permet de consulter
et de tester une API depuis un navigateur.

Nous avons ajouté la dépendance SpringDoc
dans le fichier pom.xml.

Version utilisée : 2.2.0

Adresse Swagger UI :

http://localhost:8081/api/swagger-ui/index.html

Adresse de la documentation OpenAPI :

http://localhost:8081/api/v3/api-docs

### 5. Configuration de Swagger

Nous avons créé OpenApiConfig.java
pour personnaliser la documentation.

Informations configurées :
- Titre : AutoLoc API
- Description : API REST de gestion de location de véhicules
- Version : 1.0.0

Nous avons utilisé les annotations :
- @Configuration
- @Bean

### 6. Annotations Swagger

| Annotation | Rôle |
|---|---|
| @Tag | Organiser les endpoints par groupe |
| @Operation | Décrire une opération |
| @ApiResponse | Documenter un code HTTP |
| @Parameter | Décrire un paramètre |

Nous avons ajouté ces annotations
dans les contrôleurs REST.

### 7. Exemple de test Swagger

Nous avons créé un contrat
avec un montant de 650.

Swagger a retourné le code 201
avec un identifiant généré automatiquement.

Nous avons également testé la consultation
d'un contrat inexistant avec l'identifiant 9999.

Le résultat obtenu était 404 Not Found.

### 8. Différence entre Postman et Swagger

Postman :
Permet de créer, organiser et tester
les requêtes HTTP avec des scripts.

Swagger :
Permet de documenter et de tester
les endpoints directement depuis
une interface web.

Les deux outils sont complémentaires.

### Conclusion

Nous avons utilisé Postman pour tester
les fonctionnalités de l'API.

Swagger permet de faciliter
la compréhension et l'utilisation de l'API.

Après la création des neuf contrôleurs,
l'application a démarré correctement.

Les tests des autres contrôleurs
restent à compléter selon les codes
HTTP attendus dans le tableau A.


## D. Observations SonarQube

### 1. Annotation conteneur inutile — java:S1710

Fichiers concernés :
- ContratController.java
- PaiementController.java

Problème :

Nous avons utilisé @ApiResponses
pour regrouper plusieurs annotations
@ApiResponse.

SonarQube a signalé que cette annotation
conteneur n'était pas nécessaire.

Avant :

@ApiResponses({
@ApiResponse(responseCode = "200"),
@ApiResponse(responseCode = "404")
})

Correction :

@ApiResponse(responseCode = "200")
@ApiResponse(responseCode = "404")

Nous avons également supprimé
l'import inutilisé ApiResponses.

Résultat :

Les anomalies liées à cette règle
ont été corrigées.

### 2. Fuseau horaire implicite — java:S8688

Fichier concerné :
GlobalExceptionHandler.java

Problème :

Nous avons utilisé LocalDateTime.now()
sans préciser le fuseau horaire.

Cette méthode dépend du fuseau horaire
configuré sur la machine.

Correction :

Nous avons remplacé :

LocalDateTime.now().toString()

Par :

LocalDateTime.now(
ZoneId.of("Africa/Tunis")
).toString()

Nous avons ajouté l'import :

import java.time.ZoneId;

Résultat :

Les deux anomalies de GlobalExceptionHandler
ont été corrigées.

### 3. Exposition directe des entités JPA — java:S4684

Fichiers concernés lors de l'analyse :
- ContratController.java
- VehiculeController.java

Problème :

Les méthodes POST et PUT utilisent
directement les entités JPA avec @RequestBody.

Exemple :

public Contrat create(@RequestBody Contrat contrat)

Cette pratique peut provoquer
un risque de Mass Assignment.

Un utilisateur peut envoyer des attributs
qui ne devraient pas être modifiables
directement depuis une requête HTTP.

Solution envisagée :

Utiliser des DTO pour contrôler
les données reçues par les contrôleurs.

DTO signifie Data Transfer Object.

État :

Le problème a été identifié.
La correction sera réalisée
dans le chapitre consacré aux DTO.

### 4. Tableau récapitulatif des anomalies

| Règle | Problème | Correction | État |
|---|---|---|---|
| java:S1710 | Annotation conteneur inutile | Utilisation directe de @ApiResponse | Corrigé |
| java:S8688 | Fuseau horaire implicite | Utilisation de ZoneId | Corrigé |
| java:S4684 | Exposition directe des entités JPA | Utilisation de DTO | Reporté |

### 5. Résultats de l'analyse SonarQube

Lors de notre première analyse,
SonarQube a détecté 11 anomalies.

| Fichier | Avant | Après |
|---|---|---|
| ContratController.java | 6 | 2 |
| PaiementController.java | 1 | 0 |
| GlobalExceptionHandler.java | 2 | 0 |
| VehiculeController.java | 2 | 2 |
| Total | 11 | 4 |

Nous avons corrigé sept anomalies.

Les quatre anomalies restantes
concernent l'exposition directe
des entités JPA.

Ce résultat correspond à l'analyse
effectuée avant l'ajout
des derniers contrôleurs.

### Conclusion

SonarQube permet d'améliorer
la qualité et la maintenabilité du code.

Il permet également de détecter
des risques liés à la sécurité.


## E. Questions de compréhension

### 1. Quel composant reçoit toutes les requêtes et comment retrouve-t-il la méthode du contrôleur à appeler ?

C'est le DispatcherServlet de Spring MVC.

Il reçoit les requêtes HTTP destinées
à l'application Spring MVC.

Il utilise les mappings des contrôleurs
pour retrouver la méthode correspondante
selon l'URL et la méthode HTTP.

Exemple :

GET /api/contrats/1

Cette requête appelle findById()
dans ContratController grâce
à @GetMapping("/{id}").

Le contrôleur appelle ensuite
la couche Service.

### 2. Pourquoi ContratController dépend-il de IContratService et non de ContratRepository ou ContratServiceImpl ?

Pour respecter l'architecture multicouche
et réduire le couplage entre les classes.

Le Controller reçoit les requêtes HTTP.

Le Service contient la logique métier.

Le Repository permet d'accéder
à la base de données.

En utilisant IContratService,
nous pouvons modifier l'implémentation
du service sans modifier le contrôleur.

Cela facilite également les tests
et la maintenance de l'application.

### 3. Pourquoi un POST retourne-t-il 201 et un DELETE 204 ? Pourquoi une ressource absente retourne-t-elle 404 et non 500 ?

Le code 201 Created indique
qu'une nouvelle ressource a été créée.

Le code 204 No Content indique
que la suppression a réussi
sans contenu dans la réponse.

Le code 404 Not Found indique
que la ressource demandée n'existe pas.

Dans notre application,
ResourceNotFoundException est traitée
par GlobalExceptionHandler.

Le code 500 correspond à une erreur
interne inattendue du serveur.

Une ressource inexistante est un cas prévu
et ne doit donc pas retourner 500.

### 4. Pourquoi PaiementController expose-t-il uniquement des GET ? Quelle réponse reçoit un POST /api/paiements ?

PaiementController est en lecture seule.

Il permet uniquement :
- findAll()
- findById(Long id)

Les paiements sont gérés
à travers les contrats.

La création et la suppression des paiements
peuvent être réalisées par cascade
depuis le contrat.

Aucune méthode POST n'est définie
dans PaiementController.

Une requête POST /api/paiements
doit donc retourner 405 Method Not Allowed.

### 5. Quels sont les risques de l'exposition directe des entités JPA ? Pourquoi utiliser @JsonManagedReference pour Contrat.paiements et @JsonIgnore pour Agence.vehicules ?

L'exposition directe des entités JPA
peut provoquer plusieurs problèmes :

- Risque de Mass Assignment.
- Exposition de données internes.
- Boucles infinies pendant la sérialisation.
- Chargement de données inutiles.
- Couplage entre l'API et les entités JPA.

Pour améliorer cette situation,
nous pouvons utiliser des DTO.

Dans Contrat.paiements,
nous utilisons @JsonManagedReference
pour conserver les paiements
dans le JSON du contrat.

Dans Paiement.contrat,
nous utilisons @JsonBackReference
pour éviter la répétition du contrat.

Pour Agence.vehicules,
@JsonIgnore est la solution proposée
dans le fascicule pour masquer
la collection des véhicules
et éviter une boucle JSON.


## Conclusion générale

Dans cet atelier, nous avons créé
la couche Web de notre application AutoLoc
en utilisant Spring MVC.

Nous avons créé neuf contrôleurs REST
et exposé 42 endpoints.

Nous avons utilisé l'injection par constructeur
pour respecter l'architecture multicouche.

Nous avons également centralisé
la gestion des exceptions
avec GlobalExceptionHandler.

Postman nous a permis de tester
les opérations CRUD et les réponses HTTP.

SpringDoc et Swagger ont été utilisés
pour documenter notre API REST.

Enfin, nous avons utilisé SonarQube
pour analyser et améliorer
la qualité du code.

Après l'ajout de tous les contrôleurs,
l'application Spring Boot démarre correctement
sur le port 8081 avec le context path /api.
