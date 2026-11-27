package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

/**
 * L'échéance d'un contrat est la date de fin de sa réservation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Du lundi au vendredi à 7h00 : contrats dont l'échéance tombe dans les 48 heures
     * (aujourd'hui, demain ou après-demain), hors réservations annulées ou terminées.
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public void identifierContratsArrivantAEcheance() {
        LocalDate aujourdhui = LocalDate.now();
        List<Contrat> contrats = contratRepository.findByReservationDateFinBetweenAndReservationStatutNotIn(
                aujourdhui, aujourdhui.plusDays(2), EnumSet.of(StatutReservation.ANNULEE, StatutReservation.TERMINEE));

        log.info("{} contrat(s) arrivant à échéance sous 48 heures", contrats.size());
        contrats.forEach(contrat -> {
            Reservation reservation = contrat.getReservation();
            log.info("Contrat {} - réservation {} - client {} {} - échéance le {}",
                    contrat.getIdContrat(), reservation.getIdReservation(),
                    reservation.getClient().getNom(), reservation.getClient().getPrenom(),
                    reservation.getDateFin());
        });
    }
}
