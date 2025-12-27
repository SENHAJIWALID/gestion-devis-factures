package com.gestion.gestiondevisfactures.java.repository;

import com.gestion.gestiondevisfactures.java.entity.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    // Méthodes correctes qui correspondent aux champs de l'entité
    List<Produit> findByCategorie(String categorie);
    List<Produit> findByNomContainingIgnoreCase(String nom);
}