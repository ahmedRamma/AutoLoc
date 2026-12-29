package tn.esprit.autoloc.web.dto;

import java.math.BigDecimal;

/**
 * Projection JPQL : chiffre d'affaires d'une agence (somme des montants de ses contrats).
 */
public record ChiffreAffairesAgenceDTO(Long idAgence, String nom, String ville, BigDecimal chiffreAffaires) {
}
