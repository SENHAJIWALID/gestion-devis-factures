package com.gestion.gestiondevisfactures.java.controller;

import com.gestion.gestiondevisfactures.java.entity.Facture;
import com.gestion.gestiondevisfactures.java.service.FactureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/factures")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class FactureController {

    private final FactureService factureService;

    // GET /api/factures - Récupérer toutes les factures
    @GetMapping
    public ResponseEntity<List<Facture>> getAllFactures() {
        return ResponseEntity.ok(factureService.getAllFactures());
    }

    // GET /api/factures/{id} - Récupérer une facture par ID
    @GetMapping("/{id}")
    public ResponseEntity<Facture> getFactureById(@PathVariable Long id) {
        return factureService.getFactureById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/factures/client/{clientId} - Factures d'un client
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Facture>> getFacturesParClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(factureService.getFacturesParClient(clientId));
    }

    // GET /api/factures/statut/{statut} - Factures par statut
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Facture>> getFacturesParStatut(@PathVariable Facture.StatutFacture statut) {
        return ResponseEntity.ok(factureService.getFacturesParStatut(statut));
    }

    // POST /api/factures/devis/{devisId} - Créer facture depuis devis
    @PostMapping("/devis/{devisId}")
    public ResponseEntity<Facture> creerFactureDepuisDevis(@PathVariable Long devisId) {
        try {
            Facture nouvelleFacture = factureService.creerFactureDepuisDevis(devisId);
            return ResponseEntity.status(HttpStatus.CREATED).body(nouvelleFacture);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // POST /api/factures - Créer facture directe (simplifiée)
    @PostMapping
    public ResponseEntity<Facture> creerFacture(@RequestBody FactureRequest request) {
        try {
            Facture nouvelleFacture = factureService.creerFactureDirecte(
                    request.getClientId(),
                    request.getMontantHT(),
                    request.getTva()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(nouvelleFacture);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // PUT /api/factures/{id}/payer - Marquer comme payée
    @PutMapping("/{id}/payer")
    public ResponseEntity<Facture> payerFacture(
            @PathVariable Long id,
            @RequestBody PaiementRequest request) {
        try {
            Facture facturePayee = factureService.marquerPayee(id, request.getModePaiement());
            return ResponseEntity.ok(facturePayee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // PUT /api/factures/{id}/partiel - Marquer partiellement payée
    @PutMapping("/{id}/partiel")
    public ResponseEntity<Facture> marquerPartiellementPayee(@PathVariable Long id) {
        try {
            Facture facture = factureService.marquerPartiellementPayee(id);
            return ResponseEntity.ok(facture);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // PUT /api/factures/{id}/annuler - Annuler une facture
    @PutMapping("/{id}/annuler")
    public ResponseEntity<Facture> annulerFacture(@PathVariable Long id) {
        try {
            Facture factureAnnulee = factureService.annulerFacture(id);
            return ResponseEntity.ok(factureAnnulee);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // DELETE /api/factures/{id} - Supprimer une facture
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerFacture(@PathVariable Long id) {
        try {
            factureService.supprimerFacture(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // GET /api/factures/impayees - Factures impayées
    @GetMapping("/impayees")
    public ResponseEntity<List<Facture>> getFacturesImpayees() {
        return ResponseEntity.ok(factureService.getFacturesImpayees());
    }

    // GET /api/factures/stats - Statistiques
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalFactures", factureService.compterFactures());
        stats.put("facturesEnAttente", factureService.compterFacturesEnAttente());
        stats.put("chiffreAffaires", factureService.calculerChiffreAffaires());
        return ResponseEntity.ok(stats);
    }

    // Classes Request internes
    public static class FactureRequest {
        private Long clientId;
        private BigDecimal montantHT;
        private BigDecimal tva;

        // Getters and setters
        public Long getClientId() {
            return clientId;
        }

        public void setClientId(Long clientId) {
            this.clientId = clientId;
        }

        public BigDecimal getMontantHT() {
            return montantHT;
        }

        public void setMontantHT(BigDecimal montantHT) {
            this.montantHT = montantHT;
        }

        public BigDecimal getTva() {
            return tva;
        }

        public void setTva(BigDecimal tva) {
            this.tva = tva;
        }
    }

    public static class PaiementRequest {
        private String modePaiement;

        // Getters and setters
        public String getModePaiement() {
            return modePaiement;
        }

        public void setModePaiement(String modePaiement) {
            this.modePaiement = modePaiement;
        }
    }
}