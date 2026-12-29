package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findByDateSignature(LocalDate dateSignature);

    /**
     * Contrats dont la réservation se termine entre {@code debut} et {@code fin} (bornes incluses),
     * hors réservations dans l'un des statuts exclus.
     */
    List<Contrat> findByReservationDateFinBetweenAndReservationStatutNotIn(LocalDate debut, LocalDate fin,
                                                                          Collection<StatutReservation> statutsExclus);

    /**
     * Keyword : contrats d'un client (contrat → réservation → client) recherché par nom et prénom.
     */
    List<Contrat> findByReservationClientNomAndReservationClientPrenom(String nom, String prenom);

    /**
     * JPQL : contrats dont l'échéance (date de fin de la réservation) tombe entre {@code aujourdhui}
     * et {@code limite} (bornes incluses), hors réservations annulées ou terminées, de la plus proche à la plus lointaine.
     */
    @Query("""
            SELECT c FROM Contrat c
            JOIN c.reservation r
            WHERE r.dateFin BETWEEN :aujourdhui AND :limite
              AND r.statut NOT IN (tn.esprit.autoloc.domain.StatutReservation.ANNULEE,
                                   tn.esprit.autoloc.domain.StatutReservation.TERMINEE)
            ORDER BY r.dateFin, c.idContrat
            """)
    List<Contrat> findContratsArrivantAEcheance(@Param("aujourdhui") LocalDate aujourdhui,
                                                @Param("limite") LocalDate limite);
}
