package com.gestion.gestiondevisfactures.java.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "devis_detail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DevisDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_devis", nullable = false)
    @JsonBackReference
    private Devis devis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_produit", nullable = false)
    @JsonIgnoreProperties({"devisDetails", "factureDetails"})
    private Produit produit;

    @Column(nullable = false)
    private Integer quantite = 1;

    @Column(name = "prix_unitaire", precision = 10, scale = 2, nullable = false)
    private BigDecimal prixUnitaire;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTVA = new BigDecimal("20.00");

    @Column(name = "total_ht", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalHT = BigDecimal.ZERO;

    @Column(length = 500)
    private String description;

    public void calculateTotal() {
        if (prixUnitaire == null) {
            prixUnitaire = produit != null ? produit.getPrixUnitaire() : BigDecimal.ZERO;
        }
        // Calculer seulement le total HT (sans TVA)
        this.totalHT = prixUnitaire.multiply(new BigDecimal(quantite));
    }

    @PrePersist
    @PreUpdate
    protected void calculateBeforeSave() {
        if (produit != null && prixUnitaire == null) {
            prixUnitaire = produit.getPrixUnitaire();
        }
        calculateTotal();
    }
}