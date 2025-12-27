package com.gestion.gestiondevisfactures.java.repository;

import com.gestion.gestiondevisfactures.java.entity.Devis;
import com.gestion.gestiondevisfactures.java.entity.Devis.StatutDevis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DevisRepository extends JpaRepository<Devis, Long> {
    Optional<Devis> findByNumeroDevis(String numeroDevis);
    List<Devis> findByClientId(Long clientId);
    List<Devis> findByStatut(StatutDevis statut);
    Long countByNumeroDevisStartingWith(String prefix);
}
