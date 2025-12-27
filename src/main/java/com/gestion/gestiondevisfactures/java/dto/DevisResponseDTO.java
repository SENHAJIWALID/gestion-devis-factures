package com.gestion.gestiondevisfactures.java.dto;


import com.gestion.gestiondevisfactures.java.entity.Devis.StatutDevis;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class DevisResponseDTO {
    private Long id;
    private String numeroDevis;
    private Long clientId;
    private String clientNom;
    private LocalDate dateCreation;
    private LocalDate dateValidite;
    private BigDecimal totalHT;
    private BigDecimal tauxTVA;
    private BigDecimal totalTVA;
    private BigDecimal totalTTC;
    private BigDecimal remise;
    private StatutDevis statut;
    private String notes;
    private List<DevisLigneResponseDTO> lignes;
}

@Data
class DevisLigneResponseDTO {
    private Long produitId;
    private String produitNom;
    private BigDecimal prixUnitaire;
    private Integer quantite;
    private BigDecimal totalLigne;
}
