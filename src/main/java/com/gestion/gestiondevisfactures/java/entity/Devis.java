package com.gestion.gestiondevisfactures.java.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "devis")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Devis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_devis", unique = true, nullable = false)
    private String numeroDevis;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_client", nullable = false)
    @JsonIncludeProperties({"id", "nom", "email"})
    private Client client;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_validite")
    private LocalDate dateValidite;

    @Column(name = "total_ht", precision = 10, scale = 2)
    private BigDecimal totalHT = BigDecimal.ZERO;

    @Column(name = "taux_tva", precision = 5, scale = 2)
    private BigDecimal tauxTVA = new BigDecimal("20.00");

    @Column(name = "total_tva", precision = 10, scale = 2)
    private BigDecimal totalTVA = BigDecimal.ZERO;

    @Column(name = "total_ttc", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalTTC = BigDecimal.ZERO;

    @Column(name = "remise", precision = 5, scale = 2)
    private BigDecimal remise = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutDevis statut = StatutDevis.BROUILLON;

    @Column(name = "notes", length = 2000)
    private String notes;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "devis", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnore
    private List<DevisDetail> details = new ArrayList<>();

    @OneToOne(mappedBy = "devis", fetch = FetchType.LAZY)
    @JsonIgnore
    private Facture facture;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateCreation == null) {
            dateCreation = LocalDate.now();
        }
        if (dateValidite == null) {
            dateValidite = dateCreation.plusDays(30);
        }
    }

    public enum StatutDevis {
        BROUILLON,
        ENVOYE,
        VALIDE,
        REFUSE,
        CONVERTI,
        EXPIRE,
        FACTURE
    }

    public void addDetail(DevisDetail detail) {
        details.add(detail);
        detail.setDevis(this);
    }

    public void removeDetail(DevisDetail detail) {
        details.remove(detail);
        detail.setDevis(null);
    }

    public void calculateTotals() {
        this.totalHT = BigDecimal.ZERO;

        // Calculate total HT from all details
        for (DevisDetail detail : details) {
            if (detail != null && detail.getPrixUnitaire() != null && detail.getQuantite() != null) {
                BigDecimal sousTotal = detail.getPrixUnitaire()
                        .multiply(BigDecimal.valueOf(detail.getQuantite()));
                this.totalHT = this.totalHT.add(sousTotal);
            }
        }

        // Apply discount on total HT
        if (remise != null && remise.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal montantRemise = totalHT.multiply(remise).divide(new BigDecimal("100"));
            totalHT = totalHT.subtract(montantRemise);
        }

        // Calculate VAT and total TTC
        if (tauxTVA != null) {
            this.totalTVA = totalHT.multiply(tauxTVA).divide(new BigDecimal("100"));
            this.totalTTC = totalHT.add(totalTVA);
        }
    }

    // French version for compatibility
    public void calculerTotaux() {
        calculateTotals();
    }

    public boolean isValid() {
        return statut == StatutDevis.VALIDE &&
                dateValidite != null &&
                !dateValidite.isBefore(LocalDate.now());
    }

    @JsonProperty("clientNom")
    public String getClientNom() {
        return client != null ? client.getNom() : "";
    }
}