package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    /**
     * Keyword : agences ayant au moins un contrat (agence → véhicules → réservations → contrat)
     * dont le montant total dépasse {@code montant}. {@code Distinct} : une agence n'apparaît qu'une fois.
     */
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);

    /**
     * JPQL : chiffre d'affaires (somme des montants des contrats) de chaque agence, du plus élevé au plus faible.
     * Les jointures externes gardent les agences sans contrat, avec un chiffre d'affaires de 0.
     */
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO(
                       a.idAgence, a.nom, a.ville, COALESCE(SUM(c.montantTotal), 0))
            FROM Agence a
            LEFT JOIN a.vehicules v
            LEFT JOIN v.reservations r
            LEFT JOIN r.contrat c
            GROUP BY a.idAgence, a.nom, a.ville
            ORDER BY COALESCE(SUM(c.montantTotal), 0) DESC, a.idAgence
            """)
    List<ChiffreAffairesAgenceDTO> calculerChiffreAffairesParAgence();
}
