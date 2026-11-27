package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    /**
     * Chaque jour à 1h00 : les locations en cours (CONFIRMEE) dont la date de fin est passée sont clôturées
     * (TERMINEE) et leur véhicule redevient DISPONIBLE, sauf s'il est en maintenance.
     * Les modifications des entités gérées sont enregistrées à la fin de la transaction.
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void terminerLocationsEtLibererVehicules() {
        List<Reservation> locationsTerminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, LocalDate.now());

        locationsTerminees.forEach(reservation -> {
            reservation.setStatut(StatutReservation.TERMINEE);
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule.getStatut() != StatutVehicule.MAINTENANCE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
            }
            log.info("Réservation {} terminée - véhicule {} : {}", reservation.getIdReservation(),
                    vehicule.getImmatriculation(), vehicule.getStatut());
        });
        log.info("{} location(s) clôturée(s)", locationsTerminees.size());
    }
}
