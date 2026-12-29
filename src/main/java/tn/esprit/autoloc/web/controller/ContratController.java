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
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratUpdateRequest;
import tn.esprit.autoloc.web.dto.PaiementRequest;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Contrats", description = "Gestion des contrats")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    @Operation(summary = "Lister les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats")
    @GetMapping
    public List<ContratDTO> findAll() {
        return contratService.findAll();
    }

    @Operation(summary = "Consulter un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat trouvé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @GetMapping("/{id}")
    public ContratDTO findById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        return contratService.findById(id);
    }

    @Operation(summary = "Créer un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides : montant manquant ou négatif, paiement invalide"),
            @ApiResponse(responseCode = "404", description = "Ressource liée introuvable")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO create(@Valid @RequestBody ContratRequest request) {
        return contratService.create(request);
    }

    @Operation(summary = "Modifier un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable, ou ressource liée introuvable")
    })
    @PutMapping("/{id}")
    public ContratDTO update(@Parameter(description = "Identifiant du contrat") @PathVariable Long id,
                         @Valid @RequestBody ContratUpdateRequest request) {
        return contratService.update(id, request);
    }

    @Operation(summary = "Supprimer un contrat")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Contrat supprimé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du contrat") @PathVariable Long id) {
        contratService.deleteById(id);
    }

    @Operation(summary = "Ajouter un paiement à un contrat",
            description = "Le paiement est créé par cascade : c'est le contrat qui porte ses paiements.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Paiement ajouté, contrat mis à jour"),
            @ApiResponse(responseCode = "400", description = "Paiement invalide"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    })
    @PostMapping("/{idContrat}/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO addPaiement(@Parameter(description = "Identifiant du contrat") @PathVariable Long idContrat,
                                       @Valid @RequestBody PaiementRequest request) {
        return contratService.addPaiement(idContrat, request);
    }

    @Operation(summary = "Retirer un paiement d'un contrat",
            description = "Le paiement retiré est supprimé en base (orphanRemoval).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Paiement retiré, contrat mis à jour"),
            @ApiResponse(responseCode = "404", description = "Contrat ou paiement introuvable")
    })
    @DeleteMapping("/{idContrat}/paiements/{idPaiement}")
    public ContratDTO removePaiement(@Parameter(description = "Identifiant du contrat") @PathVariable Long idContrat,
                                          @Parameter(description = "Identifiant du paiement") @PathVariable Long idPaiement) {
        return contratService.removePaiement(idContrat, idPaiement);
    }

    @Operation(summary = "Affecter un contrat à une réservation",
            description = "Le contrat est recherché par sa date de signature, la réservation par ses dates de début et de fin "
                    + "(format AAAA-MM-JJ).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrat affecté à la réservation"),
            @ApiResponse(responseCode = "400", description = "Critère ambigu, date invalide, ou réservation déjà liée à un autre contrat"),
            @ApiResponse(responseCode = "404", description = "Contrat ou réservation introuvable")
    })
    @PutMapping("/reservation")
    public ContratDTO affecterContratAReservation(
            @Parameter(description = "Date de signature du contrat") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @Parameter(description = "Date de début de la réservation") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la réservation") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return contratService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Contrats d'un client",
            description = "Requête keyword : findByReservationClientNomAndReservationClientPrenom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrats du client (liste vide si aucun)"),
            @ApiResponse(responseCode = "400", description = "Nom ou prénom manquant")
    })
    @GetMapping("/client")
    public List<ContratDTO> findContratsClient(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return contratService.findContratsClient(nom, prenom);
    }

    @Operation(summary = "Contrats arrivant à échéance sous N heures",
            description = "Requête JPQL : contrats dont la réservation (ni annulée, ni terminée) se termine entre "
                    + "aujourd'hui et le jour atteint dans N heures, de l'échéance la plus proche à la plus lointaine.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contrats arrivant à échéance"),
            @ApiResponse(responseCode = "400", description = "Nombre d'heures manquant, invalide ou non positif")
    })
    @GetMapping("/echeance")
    public List<ContratDTO> findContratsArrivantAEcheance(
            @Parameter(description = "Nombre d'heures (N > 0)", example = "48") @RequestParam long heures) {
        return contratService.findContratsArrivantAEcheance(heures);
    }
}
