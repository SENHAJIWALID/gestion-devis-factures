package com.gestion.gestiondevisfactures.java.service;

import com.gestion.gestiondevisfactures.java.entity.*;
import com.gestion.gestiondevisfactures.java.repository.ClientRepository;
import com.gestion.gestiondevisfactures.java.repository.DevisRepository;
import com.gestion.gestiondevisfactures.java.repository.ProduitRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DevisService {

    private final DevisRepository devisRepository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final ProduitService produitService;

    // Create a new quote
    public Devis creerDevis(Long clientId, List<DevisLigne> lignes, BigDecimal remise, String notes) {
        // Verify client
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'id: " + clientId));

        // Create the quote
        Devis devis = new Devis();
        devis.setClient(client);
        devis.setRemise(remise != null ? remise : BigDecimal.ZERO);
        devis.setNotes(notes);
        devis.setStatut(Devis.StatutDevis.BROUILLON);

        // Add lines
        for (DevisLigne ligne : lignes) {
            Produit produit = produitRepository.findById(ligne.getProduitId())
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + ligne.getProduitId()));

            // Check stock
            if (!produitService.verifierDisponibilite(ligne.getProduitId(), ligne.getQuantite())) {
                throw new RuntimeException("Stock insuffisant pour le produit: " + produit.getNom());
            }

            DevisDetail detail = new DevisDetail();
            detail.setDevis(devis);
            detail.setProduit(produit);
            detail.setQuantite(ligne.getQuantite());
            detail.setDescription(ligne.getDescription());

            devis.addDetail(detail);
        }

        // Calculate totals - IMPORTANT: Use correct method name
        devis.calculateTotals();

        // Generate quote number
        devis.setNumeroDevis(genererNumeroDevis());

        return devisRepository.save(devis);
    }

    // Inner class for quote lines
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DevisLigne {
        private Long produitId;
        private Integer quantite = 1;
        private String description;
    }

    // Get all quotes
    @Transactional(readOnly = true)
    public List<Devis> getAllDevis() {
        return devisRepository.findAll();
    }

    // Get quote by ID
    @Transactional(readOnly = true)
    public Optional<Devis> getDevisById(Long id) {
        return devisRepository.findById(id);
    }

    // Get quotes by client
    @Transactional(readOnly = true)
    public List<Devis> getDevisParClient(Long clientId) {
        return devisRepository.findByClientId(clientId);
    }

    // Get quotes by status
    @Transactional(readOnly = true)
    public List<Devis> getDevisParStatut(Devis.StatutDevis statut) {
        return devisRepository.findByStatut(statut);
    }

    // Validate a quote
    public Devis validerDevis(Long id) {
        Devis devis = devisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        // Check if quote is not expired
        if (devis.getDateValidite().isBefore(LocalDate.now())) {
            throw new RuntimeException("Le devis est expiré");
        }

        // Check stock for all lines
        for (DevisDetail detail : devis.getDetails()) {
            if (!produitService.verifierDisponibilite(detail.getProduit().getId(), detail.getQuantite())) {
                throw new RuntimeException("Stock insuffisant pour le produit: " + detail.getProduit().getNom());
            }
        }

        devis.setStatut(Devis.StatutDevis.VALIDE);
        return devisRepository.save(devis);
    }

    // Mark quote as sent
    public Devis marquerEnvoye(Long id) {
        Devis devis = devisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        devis.setStatut(Devis.StatutDevis.ENVOYE);
        return devisRepository.save(devis);
    }

    // Reject a quote
    public Devis refuserDevis(Long id, String raison) {
        Devis devis = devisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        devis.setStatut(Devis.StatutDevis.REFUSE);
        devis.setNotes(devis.getNotes() + "\nRaison du refus: " + raison);
        return devisRepository.save(devis);
    }

    // Mark quote as converted to invoice
    public Devis marquerConverti(Long id) {
        Devis devis = devisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        devis.setStatut(Devis.StatutDevis.FACTURE);
        log.info("Devis {} marqué comme converti en facture", id);
        return devisRepository.save(devis);
    }

    // Update a quote
    public Devis modifierDevis(Long id, List<DevisLigne> nouvellesLignes, BigDecimal remise, String notes) {
        Devis devis = devisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        // Check if quote is not already converted to invoice
        if (devis.getStatut() == Devis.StatutDevis.FACTURE) {
            throw new RuntimeException("Impossible de modifier un devis déjà converti en facture");
        }

        // Remove old lines
        devis.getDetails().clear();

        // Add new lines
        for (DevisLigne ligne : nouvellesLignes) {
            Produit produit = produitRepository.findById(ligne.getProduitId())
                    .orElseThrow(() -> new RuntimeException("Produit non trouvé avec l'id: " + ligne.getProduitId()));

            DevisDetail detail = new DevisDetail();
            detail.setDevis(devis);
            detail.setProduit(produit);
            detail.setQuantite(ligne.getQuantite());
            detail.setDescription(ligne.getDescription());

            devis.addDetail(detail);
        }

        // Update other fields
        devis.setRemise(remise != null ? remise : BigDecimal.ZERO);
        devis.setNotes(notes);

        // Recalculate totals - IMPORTANT: Use correct method name
        devis.calculateTotals();

        // Return to draft status if modified
        if (devis.getStatut() != Devis.StatutDevis.BROUILLON) {
            devis.setStatut(Devis.StatutDevis.BROUILLON);
        }

        return devisRepository.save(devis);
    }

    // Delete a quote
    public void supprimerDevis(Long id) {
        Devis devis = devisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Devis non trouvé"));

        // Check if quote is not already converted to invoice
        if (devis.getStatut() == Devis.StatutDevis.FACTURE) {
            throw new RuntimeException("Impossible de supprimer un devis déjà converti en facture");
        }

        devisRepository.deleteById(id);
        log.info("Devis {} supprimé", id);
    }

    // Check if a quote is valid for conversion
    @Transactional(readOnly = true)
    public boolean estValidePourConversion(Long id) {
        return devisRepository.findById(id)
                .map(devis -> devis.getStatut() == Devis.StatutDevis.VALIDE &&
                        devis.getDateValidite().isAfter(LocalDate.now()))
                .orElse(false);
    }

    // Get expired quotes
    @Transactional(readOnly = true)
    public List<Devis> getDevisExpires() {
        return devisRepository.findAll().stream()
                .filter(devis -> devis.getDateValidite().isBefore(LocalDate.now()) &&
                        devis.getStatut() != Devis.StatutDevis.FACTURE)
                .toList();
    }

    // Generate unique quote number
    private String genererNumeroDevis() {
        String annee = String.valueOf(LocalDate.now().getYear());
        String prefix = "DEV-" + annee + "-";

        Long count = devisRepository.countByNumeroDevisStartingWith(prefix);
        String numero = String.format("%04d", count + 1);

        return prefix + numero;
    }
}