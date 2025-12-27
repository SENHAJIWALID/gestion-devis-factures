package com.gestion.gestiondevisfactures.java.entity;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "facture")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_facture", unique = true, nullable = false)
    private String numeroFacture;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_client", nullable = false)
    @JsonIncludeProperties({"id", "nom", "email"}) // Only include these fields
    private Client client;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_devis")
    @JsonIgnore
    private Devis devis; // Si facture créée depuis un devis

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Column(name = "montant_ht", precision = 10, scale = 2)
    private BigDecimal montantHT = BigDecimal.ZERO;

    @Column(name = "tva", precision = 5, scale = 2)
    private BigDecimal tva = new BigDecimal("20.00");

    @Column(name = "montant_ttc", precision = 10, scale = 2, nullable = false)
    private BigDecimal montantTTC = BigDecimal.ZERO;

    @Column(name = "mode_paiement")
    private String modePaiement; // VIREMENT, CHEQUE, ESPECES, CARTE

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutFacture statut = StatutFacture.EN_ATTENTE;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (dateEmission == null) {
            dateEmission = LocalDate.now();
        }
        if (dateEcheance == null) {
            dateEcheance = dateEmission.plusDays(30); // Échéance 30 jours
        }
    }

    public enum StatutFacture {
        EN_ATTENTE,
        PAYEE,
        PARTIELLEMENT_PAYEE,
        ANNULEE
    }

    // Helper method for JSON
    @JsonProperty("clientNom")
    public String getClientNom() {
        return client != null ? client.getNom() : "";
    }
}