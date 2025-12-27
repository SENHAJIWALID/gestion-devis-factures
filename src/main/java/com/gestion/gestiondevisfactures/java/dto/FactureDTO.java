package com.gestion.gestiondevisfactures.java.dto;


import com.gestion.gestiondevisfactures.java.entity.Facture.StatutFacture;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FactureDTO {
    private Long id;
    private String numeroFacture;
    private Long clientId;
    private String clientNom;

    // Optionnel: si créé depuis devis
    private Long devisId;
    private String numeroDevis;

    private LocalDate dateEmission;
    private LocalDate dateEcheance;
    private BigDecimal montantHT;
    private BigDecimal tva;
    private BigDecimal montantTTC;
    private String modePaiement;
    private StatutFacture statut;
}