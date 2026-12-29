package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDuplicationRequest;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private static final String RESSOURCE = "Vehicule";

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    @Transactional
    public VehiculeDTO create(VehiculeRequest request) {
        Vehicule vehicule = vehiculeMapper.toEntity(request);
        vehicule.setAgence(findAgence(request.idAgence()));
        vehicule.setEquipements(findEquipements(request.idEquipements()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public VehiculeDTO update(Long id, VehiculeRequest request) {
        Vehicule vehicule = findOrThrow(id);
        vehiculeMapper.updateEntity(request, vehicule);
        vehicule.setAgence(findAgence(request.idAgence()));
        vehicule.setEquipements(findEquipements(request.idEquipements()));
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESSOURCE, id);
        }
        vehiculeRepository.deleteById(id);
    }

    /**
     * Patron Prototype : le véhicule existant sert de modèle, {@link Vehicule#copier()} produit la copie,
     * le service ne fournit que ce qui doit changer (l'immatriculation).
     */
    @Override
    @Transactional
    public VehiculeDTO dupliquer(Long id, VehiculeDuplicationRequest request) {
        Vehicule modele = findOrThrow(id);
        Vehicule copie = modele.copier();
        copie.setImmatriculation(request.immatriculation());
        return vehiculeMapper.toResponse(vehiculeRepository.save(copie));
    }

    /**
     * Vehicule est le côté propriétaire du @ManyToMany : l'ajout dans son ensemble suffit à remplir vehicule_equipement.
     */
    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = findOrThrow(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(RESSOURCE, "l'immatriculation " + immatriculation));
        Maintenance maintenance = ResultatUnique.exiger(maintenanceRepository.findByDescription(description),
                "Maintenance", "la description " + description);
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);
        return vehiculeMapper.toResponse(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                      LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        return vehiculeRepository.findVehiculesDisponibles(ville, categorie, dateDebut, dateFin).stream()
                .map(vehiculeMapper::toResponse)
                .toList();
    }

    private Set<Equipement> findEquipements(Set<Long> idEquipements) {
        Set<Equipement> equipements = new HashSet<>();
        if (idEquipements != null) {
            idEquipements.forEach(idEquipement -> equipements.add(equipementRepository.findById(idEquipement)
                    .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement))));
        }
        return equipements;
    }

    private Vehicule findOrThrow(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESSOURCE, id));
    }

    private Agence findAgence(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    }
}
