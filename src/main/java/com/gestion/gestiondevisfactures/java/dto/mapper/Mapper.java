package com.gestion.gestiondevisfactures.java.dto.mapper;

import com.gestion.gestiondevisfactures.java.dto.*;
import com.gestion.gestiondevisfactures.java.entity.*;
import org.springframework.stereotype.Component;

@Component
public class Mapper {

    // Client
    public ClientDTO toClientDTO(Client client) {
        ClientDTO dto = new ClientDTO();
        dto.setId(client.getId());
        dto.setNom(client.getNom());
        dto.setEmail(client.getEmail());
        dto.setTelephone(client.getTelephone());
        dto.setAdresse(client.getAdresse());
        return dto;
    }

    public Client toClientEntity(ClientDTO dto) {
        Client client = new Client();
        client.setNom(dto.getNom());
        client.setEmail(dto.getEmail());
        client.setTelephone(dto.getTelephone());
        client.setAdresse(dto.getAdresse());
        return client;
    }

    // Produit
    public ProduitDTO toProduitDTO(Produit produit) {
        ProduitDTO dto = new ProduitDTO();
        dto.setId(produit.getId());
        dto.setNom(produit.getNom());
        dto.setDescription(produit.getDescription());
        dto.setPrixUnitaire(produit.getPrixUnitaire());
        dto.setStock(produit.getStock());
        dto.setCategorie(produit.getCategorie());
        return dto;
    }

    // Devis (vous pouvez implémenter les autres si besoin)
}