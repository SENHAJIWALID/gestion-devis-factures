package com.gestion.gestiondevisfactures.java.dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class DevisRequestDTO {
    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    private LocalDate dateValidite;
    private BigDecimal remise = BigDecimal.ZERO;
    private String notes;

    @Valid
    @NotEmpty(message = "Le devis doit contenir au moins un produit")
    private List<DevisLigneDTO> lignes;
}

@Data
class DevisLigneDTO {
    @NotNull(message = "Le produit est obligatoire")
    private Long produitId;

    @Min(value = 1, message = "La quantité doit être au moins 1")
    private Integer quantite = 1;

    private String description; // Optionnel
}
