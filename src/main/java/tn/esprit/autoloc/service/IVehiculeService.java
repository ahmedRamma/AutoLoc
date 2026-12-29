package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.dto.VehiculeDuplicationRequest;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeRequest request);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeRequest request);

    void deleteById(Long id);

    VehiculeDTO dupliquer(Long id, VehiculeDuplicationRequest request);

    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);

    List<VehiculeDTO> findVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                               LocalDate dateDebut, LocalDate dateFin);
}
