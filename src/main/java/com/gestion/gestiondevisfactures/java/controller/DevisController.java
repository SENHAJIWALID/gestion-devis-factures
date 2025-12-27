package com.gestion.gestiondevisfactures.java.controller;

import com.gestion.gestiondevisfactures.java.entity.Devis;
import com.gestion.gestiondevisfactures.java.service.DevisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devis")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DevisController {

    private final DevisService devisService;

    // GET /api/devis - Récupérer tous les devis
    @GetMapping
    public ResponseEntity<List<Devis>> getAllDevis() {
        return ResponseEntity.ok(devisService.getAllDevis());
    }

    // GET /api/devis/{id} - Récupérer un devis par ID
    @GetMapping("/{id}")
    public ResponseEntity<Devis> getDevisById(@PathVariable Long id) {
        return devisService.getDevisById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/devis/client/{clientId} - Devis d'un client
    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Devis>> getDevisParClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(devisService.getDevisParClient(clientId));
    }

    // GET /api/devis/statut/{statut} - Devis par statut
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Devis>> getDevisParStatut(@PathVariable Devis.StatutDevis statut) {
        return ResponseEntity.ok(devisService.getDevisParStatut(statut));
    }

    // GET /api/devis/expires - Devis expirés
    @GetMapping("/expires")
    public ResponseEntity<List<Devis>> getDevisExpires() {
        return ResponseEntity.ok(devisService.getDevisExpires());
    }

    // GET /api/devis/{id}/convertible - Vérifier si convertible
    @GetMapping("/{id}/convertible")
    public ResponseEntity<Boolean> estConvertible(@PathVariable Long id) {
        try {
            boolean convertible = devisService.estValidePourConversion(id);
            log.info("Vérification conversion devis {}: {}", id, convertible);
            return ResponseEntity.ok(convertible);
        } catch (Exception e) {
            log.error("Erreur lors de la vérification de conversion pour devis {}: {}", id, e.getMessage());
            return ResponseEntity.ok(false);
        }
    }

    // POST /api/devis - Créer un nouveau devis
    @PostMapping
    public ResponseEntity<Devis> creerDevis(@RequestBody DevisRequest request) {
        try {
            // Convertir les DevisLigneRequest en DevisService.DevisLigne
            List<DevisService.DevisLigne> lignes = request.getLignes().stream()
                    .map(ligne -> new DevisService.DevisLigne(
                            ligne.getProduitId(),
                            ligne.getQuantite(),
                            ligne.getDescription()
                    ))
                    .toList();

            Devis nouveauDevis = devisService.creerDevis(
                    request.getClientId(),
                    lignes,
                    request.getRemise(),
                    request.getNotes()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(nouveauDevis);
        } catch (RuntimeException e) {
            log.error("Erreur création devis: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // PUT /api/devis/{id}/valider - Valider un devis
    @PutMapping("/{id}/valider")
    public ResponseEntity<Devis> validerDevis(@PathVariable Long id) {
        try {
            Devis devisValide = devisService.validerDevis(id);
            return ResponseEntity.ok(devisValide);
        } catch (RuntimeException e) {
            log.error("Erreur validation devis {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // PUT /api/devis/{id}/envoyer - Marquer comme envoyé
    @PutMapping("/{id}/envoyer")
    public ResponseEntity<Devis> envoyerDevis(@PathVariable Long id) {
        try {
            Devis devisEnvoye = devisService.marquerEnvoye(id);
            return ResponseEntity.ok(devisEnvoye);
        } catch (RuntimeException e) {
            log.error("Erreur envoi devis {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // PUT /api/devis/{id}/refuser - Refuser un devis
    @PutMapping("/{id}/refuser")
    public ResponseEntity<Devis> refuserDevis(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String raison = request.getOrDefault("raison", "Non spécifiée");
            Devis devisRefuse = devisService.refuserDevis(id, raison);
            return ResponseEntity.ok(devisRefuse);
        } catch (RuntimeException e) {
            log.error("Erreur refus devis {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // PUT /api/devis/{id} - Modifier un devis
    @PutMapping("/{id}")
    public ResponseEntity<Devis> modifierDevis(@PathVariable Long id, @RequestBody DevisRequest request) {
        try {
            List<DevisService.DevisLigne> lignes = request.getLignes().stream()
                    .map(ligne -> new DevisService.DevisLigne(
                            ligne.getProduitId(),
                            ligne.getQuantite(),
                            ligne.getDescription()
                    ))
                    .toList();

            Devis devisModifie = devisService.modifierDevis(
                    id,
                    lignes,
                    request.getRemise(),
                    request.getNotes()
            );
            return ResponseEntity.ok(devisModifie);
        } catch (RuntimeException e) {
            log.error("Erreur modification devis {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    // DELETE /api/devis/{id} - Supprimer un devis
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerDevis(@PathVariable Long id) {
        try {
            devisService.supprimerDevis(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Erreur suppression devis {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    // ==================== CLASSES INTERNES ====================

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DevisRequest {
        private Long clientId;
        private List<DevisLigneRequest> lignes;
        private BigDecimal remise = BigDecimal.ZERO;
        private String notes;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class DevisLigneRequest {
        private Long produitId;
        private Integer quantite = 1;
        private String description;
    }
}