package tn.esprit.autoloc.service;

import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.util.List;

/**
 * Recherche par critères non uniques (nom et prénom, description, dates) : exactement un résultat est attendu.
 */
final class ResultatUnique {

    private ResultatUnique() {
    }

    static <T> T exiger(List<T> resultats, String ressource, String critere) {
        if (resultats.isEmpty()) {
            throw new ResourceNotFoundException(ressource, critere);
        }
        if (resultats.size() > 1) {
            throw new IllegalArgumentException(resultats.size() + " ressources " + ressource
                    + " correspondent à " + critere + " : critère ambigu");
        }
        return resultats.get(0);
    }
}
