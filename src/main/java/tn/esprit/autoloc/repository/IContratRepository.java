package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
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
}
