package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateDebutAndDateFin(LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);

    /**
     * Keyword : réservations d'un client pour un véhicule dont la date de fin est entre {@code dateMin}
     * et {@code dateMax} (bornes incluses), de la date de fin la plus récente à la plus ancienne.
     */
    List<Reservation> findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long idClient, Long idVehicule, LocalDate dateMin, LocalDate dateMax);
}
