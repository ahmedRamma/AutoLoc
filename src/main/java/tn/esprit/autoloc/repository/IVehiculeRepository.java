package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(String immatriculation);

    /**
     * JPQL : véhicules d'une ville (celle de leur agence) et d'une catégorie, hors maintenance,
     * sans réservation non annulée qui chevauche la période [dateDebut, dateFin].
     * Deux périodes se chevauchent si chacune commence avant (ou le jour où) l'autre se termine.
     */
    @Query("""
            SELECT v FROM Vehicule v
            WHERE v.agence.ville = :ville
              AND v.categorie = :categorie
              AND v.statut <> tn.esprit.autoloc.domain.StatutVehicule.MAINTENANCE
              AND NOT EXISTS (
                  SELECT r FROM Reservation r
                  WHERE r.vehicule = v
                    AND r.statut <> tn.esprit.autoloc.domain.StatutReservation.ANNULEE
                    AND r.dateDebut <= :dateFin
                    AND r.dateFin >= :dateDebut)
            ORDER BY v.tarifJournalier, v.idVehicule
            """)
    List<Vehicule> findVehiculesDisponibles(@Param("ville") String ville,
                                            @Param("categorie") CategorieVehicule categorie,
                                            @Param("dateDebut") LocalDate dateDebut,
                                            @Param("dateFin") LocalDate dateFin);
}
