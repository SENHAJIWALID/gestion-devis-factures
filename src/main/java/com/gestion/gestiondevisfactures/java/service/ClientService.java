package com.gestion.gestiondevisfactures.java.service;


import com.gestion.gestiondevisfactures.java.entity.Client;
import com.gestion.gestiondevisfactures.java.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    // Créer un nouveau client
    public Client creerClient(Client client) {
        // Vérifier si l'email existe déjà
        if (clientRepository.findByEmail(client.getEmail()).isPresent()) {
            throw new RuntimeException("Un client avec cet email existe déjà");
        }
        return clientRepository.save(client);
    }

    // Récupérer tous les clients
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // Récupérer un client par ID
    public Optional<Client> getClientById(Long id) {
        return clientRepository.findById(id);
    }

    // Rechercher des clients par nom
    public List<Client> rechercherParNom(String nom) {
        return clientRepository.findByNomContainingIgnoreCase(nom);
    }

    // Mettre à jour un client
    public Client modifierClient(Long id, Client clientDetails) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id: " + id));

        client.setNom(clientDetails.getNom());
        client.setEmail(clientDetails.getEmail());
        client.setTelephone(clientDetails.getTelephone());
        client.setAdresse(clientDetails.getAdresse());

        return clientRepository.save(client);
    }

    // Supprimer un client
    public void supprimerClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new RuntimeException("Client non trouvé avec l'id: " + id);
        }
        clientRepository.deleteById(id);
    }

    // Vérifier si un client existe
    public boolean clientExiste(Long id) {
        return clientRepository.existsById(id);
    }

    // Compter le nombre total de clients
    public long compterClients() {
        return clientRepository.count();
    }
}
