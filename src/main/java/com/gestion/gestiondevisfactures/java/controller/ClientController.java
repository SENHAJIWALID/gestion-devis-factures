package com.gestion.gestiondevisfactures.java.controller;

import com.gestion.gestiondevisfactures.java.entity.Client;
import com.gestion.gestiondevisfactures.java.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ClientController {

    private final ClientService clientService;

    // GET /api/clients - Récupérer tous les clients
    @GetMapping
    public ResponseEntity<List<Client>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }

    // GET /api/clients/{id} - Récupérer un client par ID
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@PathVariable Long id) {
        return clientService.getClientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/clients/recherche?nom=xxx - Rechercher des clients
    @GetMapping("/recherche")
    public ResponseEntity<List<Client>> rechercherClients(@RequestParam String nom) {
        return ResponseEntity.ok(clientService.rechercherParNom(nom));
    }

    // POST /api/clients - Créer un nouveau client
    @PostMapping
    public ResponseEntity<Client> creerClient(@Valid @RequestBody Client client) {
        try {
            Client nouveauClient = clientService.creerClient(client);
            return ResponseEntity.status(HttpStatus.CREATED).body(nouveauClient);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // PUT /api/clients/{id} - Modifier un client
    @PutMapping("/{id}")
    public ResponseEntity<Client> modifierClient(
            @PathVariable Long id,
            @Valid @RequestBody Client client) {
        try {
            Client clientModifie = clientService.modifierClient(id, client);
            return ResponseEntity.ok(clientModifie);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /api/clients/{id} - Supprimer un client
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerClient(@PathVariable Long id) {
        try {
            clientService.supprimerClient(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/clients/count - Compter les clients
    @GetMapping("/count")
    public ResponseEntity<Long> compterClients() {
        return ResponseEntity.ok(clientService.compterClients());
    }
}
