package com.gestion.gestiondevisfactures.java.repository;

import com.gestion.gestiondevisfactures.java.entity.Facture;
import com.gestion.gestiondevisfactures.java.entity.Facture.StatutFacture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {
    Optional<Facture> findByNumeroFacture(String numeroFacture);
    List<Facture> findByClientId(Long clientId);
    List<Facture> findByStatut(StatutFacture statut);
    Long countByNumeroFactureStartingWith(String prefix);

    // Nouvelle méthode pour vérifier l'existence d'une facture pour un devis
    @Query("SELECT f FROM Facture f WHERE f.devis.id = :devisId")
    Optional<Facture> findByDevisId(@Param("devisId") Long devisId);

    @Query("SELECT SUM(f.montantTTC) FROM Facture f WHERE f.statut = 'PAYEE'")
    BigDecimal calculerChiffreAffaires();

    // Statistiques supplémentaires
    @Query("SELECT COUNT(f) FROM Facture f WHERE f.dateEmission BETWEEN :startDate AND :endDate")
    Long countByDateEmissionBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}