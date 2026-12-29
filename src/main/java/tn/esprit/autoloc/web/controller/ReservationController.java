package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Réservations", description = "Gestion des reservations")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Lister les reservations")
    @ApiResponse(responseCode = "200", description = "Liste des reservations")
    @GetMapping
    public List<ReservationResponseDTO> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Consulter une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @GetMapping("/{id}")
    public ReservationResponseDTO findById(@Parameter(description = "Identifiant du réservation") @PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Créer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides : champ obligatoire manquant ou date de fin antérieure à la date de début"),
            @ApiResponse(responseCode = "404", description = "Ressource liée introuvable")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.create(request);
    }

    @Operation(summary = "Modifier une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable, ou ressource liée introuvable")
    })
    @PutMapping("/{id}")
    public ReservationResponseDTO update(@Parameter(description = "Identifiant du réservation") @PathVariable Long id,
                         @Valid @RequestBody ReservationRequest request) {
        return reservationService.update(id, request);
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réservation supprimée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable"),
            @ApiResponse(responseCode = "409", description = "Réservation encore référencée par d'autres données")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du réservation") @PathVariable Long id) {
        reservationService.deleteById(id);
    }

    @Operation(summary = "Affecter une réservation à un client",
            description = "Le client est recherché par nom et prénom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation affectée au client"),
            @ApiResponse(responseCode = "400", description = "Plusieurs clients portent ce nom et ce prénom"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable")
    })
    @PutMapping("/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long idReservation,
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return reservationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Créer une réservation et son contrat",
            description = "La réservation et le contrat (avec ses paiements éventuels) sont créés dans la même transaction.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")
    })
    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return reservationService.creerReservationEtContratAssocie(requestDTO);
    }

    @Operation(summary = "Réservations d'un client pour un véhicule",
            description = "Requête keyword : findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc. "
                    + "Réservations dont la date de fin est entre dateMin et dateMax (incluses), "
                    + "de la date de fin la plus récente à la plus ancienne (format AAAA-MM-JJ).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservations trouvées (liste vide si aucune)"),
            @ApiResponse(responseCode = "400", description = "Date manquante, invalide, ou dateMax antérieure à dateMin")
    })
    @GetMapping("/client/{idClient}/vehicule/{idVehicule}")
    public List<ReservationResponseDTO> findReservationsClientVehicule(
            @Parameter(description = "Identifiant du client") @PathVariable Long idClient,
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
            @Parameter(description = "Date de fin minimale") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateMin,
            @Parameter(description = "Date de fin maximale") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateMax) {
        return reservationService.findReservationsClientVehicule(idClient, idVehicule, dateMin, dateMax);
    }
}
