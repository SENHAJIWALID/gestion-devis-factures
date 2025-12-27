package com.gestion.gestiondevisfactures.java.service;

import com.gestion.gestiondevisfactures.java.entity.*;
import com.gestion.gestiondevisfactures.java.repository.ClientRepository;
import com.gestion.gestiondevisfactures.java.repository.DevisRepository;
import com.gestion.gestiondevisfactures.java.repository.FactureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FactureService {

    private final FactureRepository factureRepository;
    private final ClientRepository clientRepository;
    private final DevisRepository devisRepository;
    private final DevisService devisService;

    // Créer une facture depuis un devis
    @Transactional
    public Facture creerFactureDepuisDevis(Long devisId) {
        try {
            log.info("=== DÉBUT création facture depuis devis {} ===", devisId);

            Devis devis = devisRepository.findById(devisId)
                    .orElseThrow(() -> {
                        log.error("Devis non trouvé avec ID: {}", devisId);
                        return new RuntimeException("Devis non trouvé avec l'ID: " + devisId);
                    });

            log.info("Devis trouvé: ID={}, Statut={}, Numéro={}, Client={}",
                    devis.getId(), devis.getStatut(), devis.getNumeroDevis(),
                    devis.getClient() != null ? devis.getClient().getNom() : "N/A");

            // Vérifier le statut du devis
            if (devis.getStatut() != Devis.StatutDevis.VALIDE) {
                String errorMsg = "Seul un devis validé peut être converti en facture. Statut actuel: " + devis.getStatut();
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            // Vérifier la date de validité
            if (devis.getDateValidite().isBefore(LocalDate.now())) {
                String errorMsg = "Le devis est expiré. Date de validité: " + devis.getDateValidite();
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            // Vérifier si une facture existe déjà pour ce devis
            Optional<Facture> factureExistante = factureRepository.findByDevisId(devisId);
            if (factureExistante.isPresent()) {
                String errorMsg = "Une facture existe déjà pour ce devis: " + factureExistante.get().getNumeroFacture();
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }

            // Créer la facture
            Facture facture = new Facture();
            facture.setNumeroFacture(genererNumeroFacture());
            facture.setClient(devis.getClient());
            facture.setDevis(devis);
            facture.setDateEmission(LocalDate.now());
            facture.setDateEcheance(LocalDate.now().plusDays(30));

            // Utiliser les valeurs du devis
            BigDecimal totalHT = devis.getTotalHT() != null ? devis.getTotalHT() : BigDecimal.ZERO;
            BigDecimal tauxTVA = devis.getTauxTVA() != null ? devis.getTauxTVA() : new BigDecimal("20.00");
            BigDecimal totalTTC = devis.getTotalTTC() != null ? devis.getTotalTTC() : totalHT.add(
                    totalHT.multiply(tauxTVA).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP)
            );

            facture.setMontantHT(totalHT);
            facture.setTva(tauxTVA);
            facture.setMontantTTC(totalTTC);
            facture.setStatut(Facture.StatutFacture.EN_ATTENTE);

            // Sauvegarder d'abord la facture
            Facture savedFacture = factureRepository.save(facture);
            log.info("Facture créée: {}", savedFacture.getNumeroFacture());

            // Marquer le devis comme converti
            try {
                Devis devisConverti = devisService.marquerConverti(devisId);
                log.info("Devis marqué comme FACTURE: {}", devisConverti.getNumeroDevis());
            } catch (Exception e) {
                log.error("Erreur lors du marquage du devis comme converti: {}", e.getMessage());
                // Ne pas annuler la création de la facture si le marquage échoue
            }

            log.info("=== SUCCÈS: Facture créée depuis devis {} ===", devisId);
            return savedFacture;

        } catch (Exception e) {
            log.error("=== ÉCHEC création facture depuis devis {} ===", devisId);
            log.error("Message d'erreur: {}", e.getMessage());
            log.error("Stack trace:", e);
            throw new RuntimeException("Erreur lors de la création de la facture: " + e.getMessage());
        }
    }

    // Créer une facture directement (sans devis)
    @Transactional
    public Facture creerFactureDirecte(Long clientId, BigDecimal montantHT, BigDecimal tva) {
        try {
            Client client = clientRepository.findById(clientId)
                    .orElseThrow(() -> new RuntimeException("Client non trouvé avec l'ID: " + clientId));

            // Default values if null
            if (montantHT == null) {
                montantHT = BigDecimal.ZERO;
            }
            if (tva == null) {
                tva = new BigDecimal("20.00");
            }

            // Validation des montants
            if (montantHT.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Le montant HT ne peut pas être négatif");
            }
            if (tva.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Le taux de TVA ne peut pas être négatif");
            }

            // Créer la facture
            Facture facture = new Facture();
            facture.setNumeroFacture(genererNumeroFacture());
            facture.setClient(client);
            facture.setDateEmission(LocalDate.now());
            facture.setDateEcheance(LocalDate.now().plusDays(30));
            facture.setMontantHT(montantHT);
            facture.setTva(tva);

            // Calculer TTC avec arrondi
            BigDecimal montantTVA = montantHT.multiply(tva)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            facture.setMontantTTC(montantHT.add(montantTVA));
            facture.setStatut(Facture.StatutFacture.EN_ATTENTE);

            Facture savedFacture = factureRepository.save(facture);
            log.info("Facture créée directement pour le client {} : {}", clientId, savedFacture.getNumeroFacture());
            return savedFacture;
        } catch (Exception e) {
            log.error("Erreur lors de la création de la facture directe: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur lors de la création de la facture: " + e.getMessage());
        }
    }

    // Récupérer toutes les factures
    @Transactional(readOnly = true)
    public List<Facture> getAllFactures() {
        return factureRepository.findAll();
    }

    // Récupérer une facture par ID
    @Transactional(readOnly = true)
    public Optional<Facture> getFactureById(Long id) {
        return factureRepository.findById(id);
    }

    // Récupérer les factures d'un client
    @Transactional(readOnly = true)
    public List<Facture> getFacturesParClient(Long clientId) {
        return factureRepository.findByClientId(clientId);
    }

    // Récupérer les factures par statut
    @Transactional(readOnly = true)
    public List<Facture> getFacturesParStatut(Facture.StatutFacture statut) {
        return factureRepository.findByStatut(statut);
    }

    // Marquer une facture comme payée
    @Transactional
    public Facture marquerPayee(Long id, String modePaiement) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec l'ID: " + id));

        if (facture.getStatut() == Facture.StatutFacture.ANNULEE) {
            throw new RuntimeException("Impossible de marquer comme payée une facture annulée");
        }

        facture.setStatut(Facture.StatutFacture.PAYEE);
        facture.setModePaiement(modePaiement != null ? modePaiement : "VIREMENT");

        return factureRepository.save(facture);
    }

    // Marquer une facture comme partiellement payée
    @Transactional
    public Facture marquerPartiellementPayee(Long id) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec l'ID: " + id));

        if (facture.getStatut() == Facture.StatutFacture.ANNULEE) {
            throw new RuntimeException("Impossible de marquer comme partiellement payée une facture annulée");
        }

        facture.setStatut(Facture.StatutFacture.PARTIELLEMENT_PAYEE);
        return factureRepository.save(facture);
    }

    // Annuler une facture
    @Transactional
    public Facture annulerFacture(Long id) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec l'ID: " + id));

        if (facture.getStatut() == Facture.StatutFacture.PAYEE) {
            throw new RuntimeException("Impossible d'annuler une facture déjà payée");
        }

        if (facture.getStatut() == Facture.StatutFacture.PARTIELLEMENT_PAYEE) {
            throw new RuntimeException("Impossible d'annuler une facture partiellement payée");
        }

        facture.setStatut(Facture.StatutFacture.ANNULEE);
        return factureRepository.save(facture);
    }

    // Supprimer une facture
    @Transactional
    public void supprimerFacture(Long id) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facture non trouvée avec l'ID: " + id));

        // Vérifications avant suppression
        if (facture.getStatut() == Facture.StatutFacture.PAYEE) {
            throw new RuntimeException("Impossible de supprimer une facture payée");
        }

        if (facture.getStatut() == Facture.StatutFacture.PARTIELLEMENT_PAYEE) {
            throw new RuntimeException("Impossible de supprimer une facture partiellement payée");
        }

        // Si la facture a été créée depuis un devis, nous pourrions vouloir re-mettre le devis à VALIDE
        if (facture.getDevis() != null) {
            try {
                // Optionnel: Re-mettre le devis à l'état VALIDE
                Devis devis = facture.getDevis();
                if (devis.getStatut() == Devis.StatutDevis.FACTURE) {
                    devis.setStatut(Devis.StatutDevis.VALIDE);
                    devisRepository.save(devis);
                    log.info("Statut du devis {} remis à VALIDE", devis.getId());
                }
            } catch (Exception e) {
                log.warn("Impossible de modifier le statut du devis associé: {}", e.getMessage());
            }
        }

        factureRepository.deleteById(id);
        log.info("Facture supprimée: {}", id);
    }

    // Calculer le chiffre d'affaires total
    @Transactional(readOnly = true)
    public BigDecimal calculerChiffreAffaires() {
        BigDecimal ca = factureRepository.calculerChiffreAffaires();
        return ca != null ? ca : BigDecimal.ZERO;
    }

    // Récupérer les factures impayées
    @Transactional(readOnly = true)
    public List<Facture> getFacturesImpayees() {
        return factureRepository.findByStatut(Facture.StatutFacture.EN_ATTENTE);
    }

    // Compter toutes les factures
    @Transactional(readOnly = true)
    public long compterFactures() {
        return factureRepository.count();
    }

    // Compter les factures en attente
    @Transactional(readOnly = true)
    public long compterFacturesEnAttente() {
        return factureRepository.findByStatut(Facture.StatutFacture.EN_ATTENTE).size();
    }

    // Générer un numéro de facture unique
    private String genererNumeroFacture() {
        String annee = String.valueOf(LocalDate.now().getYear());
        String prefix = "FACT-" + annee + "-";

        // Compter les factures avec ce préfixe pour l'année en cours
        long count = factureRepository.findAll().stream()
                .filter(f -> f.getNumeroFacture() != null && f.getNumeroFacture().startsWith(prefix))
                .count();

        String numero = String.format("%04d", count + 1);
        return prefix + numero;
    }
}