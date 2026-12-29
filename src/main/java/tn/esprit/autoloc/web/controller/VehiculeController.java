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
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDuplicationRequest;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Véhicules", description = "Gestion des vehicules")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister les vehicules")
    @ApiResponse(responseCode = "200", description = "Liste des vehicules")
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @GetMapping("/{id}")
    public VehiculeDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @Operation(summary = "Créer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides : champ obligatoire vide ou tarif négatif"),
            @ApiResponse(responseCode = "404", description = "Ressource liée introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur unique déjà utilisée")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.create(request);
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable, ou ressource liée introuvable"),
            @ApiResponse(responseCode = "409", description = "Valeur unique déjà utilisée")
    })
    @PutMapping("/{id}")
    public VehiculeDTO update(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
                         @Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.update(id, request);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Véhicule encore référencé par d'autres données")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @Operation(summary = "Dupliquer un véhicule (patron Prototype)",
            description = "Crée un nouveau véhicule de même modèle (marque, modèle, catégorie, tarif, agence, "
                    + "équipements) avec une nouvelle immatriculation ; le statut repart à DISPONIBLE.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Copie créée"),
            @ApiResponse(responseCode = "400", description = "Immatriculation manquante ou trop longue"),
            @ApiResponse(responseCode = "404", description = "Véhicule modèle introuvable"),
            @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée")
    })
    @PostMapping("/{id}/duplication")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO dupliquer(@Parameter(description = "Identifiant du véhicule modèle") @PathVariable Long id,
                                      @Valid @RequestBody VehiculeDuplicationRequest request) {
        return vehiculeService.dupliquer(id, request);
    }

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté au véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter une maintenance à un véhicule",
            description = "La maintenance est recherchée par sa description, le véhicule par son immatriculation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance affectée au véhicule"),
            @ApiResponse(responseCode = "400", description = "Plusieurs maintenances ont cette description"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou maintenance introuvable")
    })
    @PutMapping("/maintenances")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @Parameter(description = "Description de la maintenance") @RequestParam String description,
            @Parameter(description = "Immatriculation du véhicule") @RequestParam String immatriculation) {
        return vehiculeService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @Operation(summary = "Véhicules disponibles pour une ville, une catégorie et une période",
            description = "Requête JPQL : véhicules des agences de la ville, de la catégorie demandée, hors maintenance, "
                    + "sans réservation non annulée qui chevauche la période (format AAAA-MM-JJ).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicules disponibles (liste vide si aucun)"),
            @ApiResponse(responseCode = "400", description = "Paramètre manquant, catégorie inconnue, date invalide, "
                    + "ou date de fin antérieure à la date de début")
    })
    @GetMapping("/disponibles")
    public List<VehiculeDTO> findVehiculesDisponibles(
            @Parameter(description = "Ville de l'agence", example = "Tunis") @RequestParam String ville,
            @Parameter(description = "Catégorie du véhicule") @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Début de la période") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Fin de la période") @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return vehiculeService.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin);
    }
}
