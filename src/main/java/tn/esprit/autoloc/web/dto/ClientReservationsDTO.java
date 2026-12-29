package tn.esprit.autoloc.web.dto;

/**
 * Projection JPQL : client et son nombre de réservations.
 */
public record ClientReservationsDTO(Long idClient, String nom, String prenom, Long nombreReservations) {
}
