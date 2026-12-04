
package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;

import java.util.List;

@Tag(
        name = "Clients",
        description = "Gestion des clients"
)
@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService clientService;

    // 1. Lister tous les clients
    @Operation(summary = "Lister tous les clients")
    @ApiResponse(responseCode = "200",
            description = "Liste des clients récupérée")
    @GetMapping
    public List<Client> findAll() {
        return clientService.findAll();
    }

    // 2. Consulter un client
    @Operation(summary = "Consulter un client")
    @ApiResponse(responseCode = "200",
            description = "Client trouvé")
    @ApiResponse(responseCode = "404",
            description = "Client introuvable")
    @GetMapping("/{id}")
    public Client findById(
            @Parameter(description = "Identifiant du client")
            @PathVariable Long id) {

        return clientService.findById(id);
    }

    // 3. Créer un client
    @Operation(summary = "Créer un nouveau client")
    @ApiResponse(responseCode = "201",
            description = "Client créé avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du client invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client create(@RequestBody Client client) {
        return clientService.create(client);
    }

    // 4. Modifier un client
    @Operation(summary = "Modifier un client existant")
    @ApiResponse(responseCode = "200",
            description = "Client modifié avec succès")
    @ApiResponse(responseCode = "400",
            description = "Données du client invalides")
    @ApiResponse(responseCode = "404",
            description = "Client introuvable")
    @PutMapping("/{id}")
    public Client update(
            @Parameter(description = "Identifiant du client")
            @PathVariable Long id,
            @RequestBody Client client) {

        return clientService.update(id, client);
    }

    // 5. Supprimer un client
    @Operation(summary = "Supprimer un client")
    @ApiResponse(responseCode = "204",
            description = "Client supprimé avec succès")
    @ApiResponse(responseCode = "404",
            description = "Client introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du client")
            @PathVariable Long id) {

        clientService.deleteById(id);
    }
}
