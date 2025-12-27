package com.gestion.gestiondevisfactures.java.service;

import com.gestion.gestiondevisfactures.java.entity.Client;
import com.gestion.gestiondevisfactures.java.entity.Devis;
import com.gestion.gestiondevisfactures.java.entity.Facture;
import com.gestion.gestiondevisfactures.java.entity.Produit;
import com.gestion.gestiondevisfactures.java.repository.ClientRepository;
import com.gestion.gestiondevisfactures.java.repository.DevisRepository;
import com.gestion.gestiondevisfactures.java.repository.FactureRepository;
import com.gestion.gestiondevisfactures.java.repository.ProduitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueService {

    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;
    private final DevisRepository devisRepository;
    private final FactureRepository factureRepository;
    private final FactureService factureService;

    // Obtenir toutes les statistiques
    public Map<String, Object> getStatistiquesGenerales() {
        Map<String, Object> stats = new HashMap<>();

        // Compteurs de base
        stats.put("nombreClients", clientRepository.count());
        stats.put("nombreProduits", produitRepository.count());
        stats.put("nombreDevis", devisRepository.count());
        stats.put("nombreFactures", factureRepository.count());

        // Chiffre d'affaires
        BigDecimal caTotal = factureService.calculerChiffreAffaires();
        stats.put("chiffreAffairesTotal", caTotal);

        // Taux de conversion devis → factures
        long devisValides = devisRepository.findByStatut(Devis.StatutDevis.FACTURE).size();
        long totalDevis = devisRepository.count();
        double tauxConversion = totalDevis > 0 ? (devisValides * 100.0 / totalDevis) : 0;
        stats.put("tauxConversion", Math.round(tauxConversion * 100.0) / 100.0);

        // Factures en attente
        long facturesEnAttente = factureRepository.findByStatut(Facture.StatutFacture.EN_ATTENTE).size();
        stats.put("facturesEnAttente", facturesEnAttente);

        // Produits en rupture de stock
        long produitsRupture = produitRepository.findAll().stream()
                .filter(p -> p.getStock() == 0)
                .count();
        stats.put("produitsRuptureStock", produitsRupture);

        return stats;
    }

    // Statistiques par période
    public Map<String, Object> getStatistiquesParPeriode(LocalDate dateDebut, LocalDate dateFin) {
        Map<String, Object> stats = new HashMap<>();

        // Factures payées dans la période
        List<Facture> facturesPeriode = factureRepository.findAll().stream()
                .filter(f -> f.getStatut() == Facture.StatutFacture.PAYEE)
                .filter(f -> !f.getDateEmission().isBefore(dateDebut) && !f.getDateEmission().isAfter(dateFin))
                .toList();

        BigDecimal caPeriode = facturesPeriode.stream()
                .map(Facture::getMontantTTC)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        stats.put("chiffreAffairesPeriode", caPeriode);
        stats.put("nombreFacturesPeriode", facturesPeriode.size());

        return stats;
    }

    // Top 5 clients par chiffre d'affaires
    public List<Map<String, Object>> getTop5Clients() {
        return clientRepository.findAll().stream()
                .map(client -> {
                    Map<String, Object> clientStats = new HashMap<>();
                    clientStats.put("clientId", client.getId());
                    clientStats.put("clientNom", client.getNom());

                    BigDecimal caClient = client.getFactureList() != null ?
                            client.getFactureList().stream()
                                    .filter(f -> f.getStatut() == Facture.StatutFacture.PAYEE)
                                    .map(Facture::getMontantTTC)
                                    .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;

                    clientStats.put("chiffreAffaires", caClient);
                    clientStats.put("nombreFactures", client.getFactureList() != null ? client.getFactureList().size() : 0);

                    return clientStats;
                })
                .filter(map -> ((BigDecimal) map.get("chiffreAffaires")).compareTo(BigDecimal.ZERO) > 0)
                .sorted((a, b) -> ((BigDecimal) b.get("chiffreAffaires")).compareTo((BigDecimal) a.get("chiffreAffaires")))
                .limit(5)
                .collect(Collectors.toList());
    }

    // Top 5 produits les plus vendus
    public List<Map<String, Object>> getTop5Produits() {
        return produitRepository.findAll().stream()
                .map(produit -> {
                    Map<String, Object> produitStats = new HashMap<>();
                    produitStats.put("produitId", produit.getId());
                    produitStats.put("produitNom", produit.getNom());
                    produitStats.put("stock", produit.getStock());
                    produitStats.put("prix", produit.getPrixUnitaire());
                    return produitStats;
                })
                .sorted((a, b) -> ((Integer) b.get("stock")).compareTo((Integer) a.get("stock"))) // Inverse: plus de stock = moins vendu
                .limit(5)
                .collect(Collectors.toList());
    }
}