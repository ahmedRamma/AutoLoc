package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequest request);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    ReservationResponseDTO update(Long id, ReservationRequest request);

    void deleteById(Long id);

    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);

    List<ReservationResponseDTO> findReservationsClientVehicule(Long idClient, Long idVehicule,
                                                                LocalDate dateMin, LocalDate dateMax);
}
