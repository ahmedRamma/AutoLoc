package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientReservationsDTO;

import java.util.List;

public interface IClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomAndPrenom(String nom, String prenom);

    /**
     * JPQL : clients classés par nombre de réservations décroissant.
     * Le nombre de lignes (top 5) est fixé par le {@link Pageable} : JPQL n'a pas de LIMIT.
     */
    @Query("""
            SELECT new tn.esprit.autoloc.web.dto.ClientReservationsDTO(c.idClient, c.nom, c.prenom, COUNT(r))
            FROM Client c
            JOIN c.reservations r
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r) DESC, c.idClient
            """)
    List<ClientReservationsDTO> findClientsParNombreReservations(Pageable pageable);
}
