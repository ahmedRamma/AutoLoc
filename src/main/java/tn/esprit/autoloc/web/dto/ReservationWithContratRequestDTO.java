package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import tn.esprit.autoloc.domain.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Création en une seule requête d'une réservation et de son contrat :
 * champs de {@link ReservationRequest} + champs de {@link ContratRequest} (sans idReservation, encore inconnu).
 */
public record ReservationWithContratRequestDTO(
        @NotNull(message = "La date de début est obligatoire")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        LocalDate dateFin,

        StatutReservation statut,

        @NotNull(message = "Le client est obligatoire")
        Long idClient,

        @NotNull(message = "Le véhicule est obligatoire")
        Long idVehicule,

        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @PositiveOrZero(message = "Le montant total doit être positif ou nul")
        @Digits(integer = 8, fraction = 2, message = "Le montant total doit avoir au plus 2 décimales")
        BigDecimal montantTotal,

        boolean valide,

        List<@Valid PaiementRequest> paiements
) {

    public ReservationRequest toReservationRequest() {
        return new ReservationRequest(dateDebut, dateFin, statut, idClient, idVehicule);
    }

    public ContratRequest toContratRequest(Long idReservation) {
        return new ContratRequest(dateSignature, montantTotal, valide, idReservation, paiements);
    }
}
