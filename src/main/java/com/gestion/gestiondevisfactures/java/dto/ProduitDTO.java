package com.gestion.gestiondevisfactures.java.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProduitDTO {
    private Long id;

    @NotBlank(message = "Le nom du produit est obligatoire")
    private String nom;

    private String description;

    @DecimalMin(value = "0.01", message = "Le prix doit être supérieur à 0")
    private BigDecimal prixUnitaire;

    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    private Integer stock;

    private String categorie;
}
