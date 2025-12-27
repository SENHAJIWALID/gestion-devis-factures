package com.gestion.gestiondevisfactures.java.service;

import com.gestion.gestiondevisfactures.java.entity.Produit;
import com.gestion.gestiondevisfactures.java.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProduitService {

    private final ProduitRepository produitRepository;

    // ==================== CREATE & UPDATE ====================

    public Produit creerProduit(Produit produit) {
        if (produit.getPrixUnitaire().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Le prix unitaire doit être supérieur à 0");
        }
        if (produit.getStock() < 0) {
            throw new RuntimeException("Le stock ne peut pas être négatif");
        }
        return produitRepository.save(produit);
    }

    public Produit modifierProduit(Long id, Produit produitDetails) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        produit.setNom(produitDetails.getNom());
        produit.setDescription(produitDetails.getDescription());

        if (produitDetails.getPrixUnitaire().compareTo(BigDecimal.ZERO) > 0) {
            produit.setPrixUnitaire(produitDetails.getPrixUnitaire());
        }

        if (produitDetails.getStock() >= 0) {
            produit.setStock(produitDetails.getStock());
        }

        produit.setCategorie(produitDetails.getCategorie());
        return produitRepository.save(produit);
    }

    // ==================== READ ====================

    public List<Produit> getAllProduits() {
        return produitRepository.findAll();
    }

    public Optional<Produit> getProduitById(Long id) {
        return produitRepository.findById(id);
    }

    public List<Produit> rechercherParNom(String nom) {
        return produitRepository.findByNomContainingIgnoreCase(nom);
    }

    public List<Produit> rechercherParCategorie(String categorie) {
        return produitRepository.findByCategorie(categorie);
    }

    public List<Produit> getProduitsEnStock() {
        return produitRepository.findAll().stream()
                .filter(p -> p.getStock() > 0)
                .toList();
    }

    // ==================== DELETE ====================

    /**
     * SUPPRESSION SÉCURISÉE - Vérifie d'abord si le produit est utilisé
     */
    public String supprimerProduit(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        // Vérifier si le produit est utilisé dans des devis
        if (produit.getDevisDetails() != null && !produit.getDevisDetails().isEmpty()) {
            int count = produit.getDevisDetails().size();
            return "ERREUR: Impossible de supprimer le produit \"" + produit.getNom() +
                    "\". Il est utilisé dans " + count + " devis.";
        }

        // Si pas utilisé, on peut supprimer
        produitRepository.delete(produit);
        return "SUCCÈS: Produit \"" + produit.getNom() + "\" supprimé avec succès.";
    }

    /**
     * SUPPRESSION FORCÉE - Supprime même si le produit est utilisé (avec cascade)
     * ATTENTION: Cela supprimera aussi les lignes dans devis_detail
     */
    public String supprimerProduitForce(Long id) {
        Produit produit = produitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        // Sauvegarder le nom pour le message
        String nomProduit = produit.getNom();

        // Cascade delete (grâce à cascade = CascadeType.ALL dans l'entité)
        produitRepository.delete(produit);

        return "SUCCÈS: Produit \"" + nomProduit + "\" et toutes ses références supprimés.";
    }

    // ==================== STOCK MANAGEMENT ====================

    public void diminuerStock(Long produitId, Integer quantite) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        if (produit.getStock() < quantite) {
            throw new RuntimeException("Stock insuffisant pour le produit: " + produit.getNom());
        }

        produit.setStock(produit.getStock() - quantite);
        produitRepository.save(produit);
    }

    public void augmenterStock(Long produitId, Integer quantite) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new RuntimeException("Produit non trouvé"));

        produit.setStock(produit.getStock() + quantite);
        produitRepository.save(produit);
    }

    public boolean verifierDisponibilite(Long produitId, Integer quantite) {
        return produitRepository.findById(produitId)
                .map(produit -> produit.getStock() >= quantite && quantite > 0)
                .orElse(false);
    }

    // ==================== UTILITIES ====================

    public long compterProduits() {
        return produitRepository.count();
    }

    public long compterProduitsRuptureStock() {
        return produitRepository.findAll().stream()
                .filter(p -> p.getStock() == 0)
                .count();
    }
}