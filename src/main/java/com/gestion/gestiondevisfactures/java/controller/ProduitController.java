package com.gestion.gestiondevisfactures.java.controller;

import com.gestion.gestiondevisfactures.java.entity.Produit;
import com.gestion.gestiondevisfactures.java.service.ProduitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProduitController {

    private final ProduitService produitService;

    // ==================== GET ====================

    @GetMapping
    public ResponseEntity<List<Produit>> getAllProduits() {
        return ResponseEntity.ok(produitService.getAllProduits());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produit> getProduitById(@PathVariable Long id) {
        return produitService.getProduitById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/rechercher/nom")
    public ResponseEntity<List<Produit>> rechercherParNom(@RequestParam String nom) {
        return ResponseEntity.ok(produitService.rechercherParNom(nom));
    }

    @GetMapping("/rechercher/categorie")
    public ResponseEntity<List<Produit>> rechercherParCategorie(@RequestParam String categorie) {
        return ResponseEntity.ok(produitService.rechercherParCategorie(categorie));
    }

    @GetMapping("/en-stock")
    public ResponseEntity<List<Produit>> getProduitsEnStock() {
        return ResponseEntity.ok(produitService.getProduitsEnStock());
    }

    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProduits", produitService.compterProduits());
        stats.put("ruptureStock", produitService.compterProduitsRuptureStock());
        return ResponseEntity.ok(stats);
    }

    // ==================== POST ====================

    @PostMapping
    public ResponseEntity<Produit> creerProduit(@RequestBody Produit produit) {
        try {
            Produit nouveauProduit = produitService.creerProduit(produit);
            return ResponseEntity.status(HttpStatus.CREATED).body(nouveauProduit);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ==================== PUT ====================

    @PutMapping("/{id}")
    public ResponseEntity<Produit> modifierProduit(@PathVariable Long id, @RequestBody Produit produit) {
        try {
            Produit produitModifie = produitService.modifierProduit(id, produit);
            return ResponseEntity.ok(produitModifie);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ==================== DELETE ====================

    /**
     * DELETE SÉCURISÉ - Vérifie d'abord les références
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> supprimerProduit(@PathVariable Long id) {
        try {
            String result = produitService.supprimerProduit(id);

            Map<String, String> response = new HashMap<>();

            if (result.startsWith("SUCCÈS")) {
                response.put("status", "success");
                response.put("message", result);
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", result);
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }

        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Erreur: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * DELETE FORCÉ - Supprime même si le produit est référencé
     * (Utilisez avec précaution !)
     */
    @DeleteMapping("/force/{id}")
    public ResponseEntity<Map<String, String>> supprimerProduitForce(@PathVariable Long id) {
        try {
            String result = produitService.supprimerProduitForce(id);

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", result);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Erreur: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    // ==================== STOCK MANAGEMENT ====================

    /**
     * IMPORTANT: Add this endpoint that the frontend is calling
     * Frontend calls: /api/produits/{id}/stock?quantite=X&increment=true/false
     */
    @PutMapping("/{id}/stock")
    public ResponseEntity<Map<String, String>> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantite,
            @RequestParam boolean increment) {

        try {
            // Mettre à jour le stock
            if (increment) {
                produitService.augmenterStock(id, quantite);
            } else {
                produitService.diminuerStock(id, quantite);
            }

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Stock " + (increment ? "augmenté" : "diminué") +
                    " de " + quantite + " unités");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}/stock/diminuer")
    public ResponseEntity<Map<String, String>> diminuerStock(
            @PathVariable Long id,
            @RequestParam Integer quantite) {
        try {
            produitService.diminuerStock(id, quantite);

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Stock diminué de " + quantite + " unités");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}/stock/augmenter")
    public ResponseEntity<Map<String, String>> augmenterStock(
            @PathVariable Long id,
            @RequestParam Integer quantite) {
        try {
            produitService.augmenterStock(id, quantite);

            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Stock augmenté de " + quantite + " unités");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{id}/disponibilite")
    public ResponseEntity<Map<String, Object>> verifierDisponibilite(
            @PathVariable Long id,
            @RequestParam Integer quantite) {

        boolean disponible = produitService.verifierDisponibilite(id, quantite);

        Map<String, Object> response = new HashMap<>();
        response.put("produitId", id);
        response.put("quantiteDemandee", quantite);
        response.put("disponible", disponible);

        if (!disponible) {
            produitService.getProduitById(id).ifPresent(produit -> {
                response.put("stockActuel", produit.getStock());
                response.put("message", "Stock insuffisant. Stock disponible: " + produit.getStock());
            });
        }

        return ResponseEntity.ok(response);
    }
}