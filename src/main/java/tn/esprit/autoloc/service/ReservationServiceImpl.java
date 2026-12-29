package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private static final String RESSOURCE = "Reservation";

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IContratRepository contratRepository;
    private final ReservationMapper reservationMapper;
    private final ContratMapper contratMapper;

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationRequest request) {
        return reservationMapper.toResponse(enregistrer(request));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReservationResponseDTO update(Long id, ReservationRequest request) {
        if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin de la réservation ne peut pas être antérieure à la date de début");
        }
        Reservation reservation = findOrThrow(id);
        reservationMapper.updateEntity(request, reservation);
        reservation.setClient(findClient(request.idClient()));
        reservation.setVehicule(findVehicule(request.idVehicule()));
        if (reservation.getStatut() == null) {
            reservation.setStatut(StatutReservation.EN_ATTENTE);
        }
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESSOURCE, id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = findOrThrow(idReservation);
        Client client = ResultatUnique.exiger(clientRepository.findByNomAndPrenom(nom, prenom),
                "Client", "nom = " + nom + ", prénom = " + prenom);
        reservation.setClient(client);
        return reservationMapper.toResponse(reservationRepository.save(reservation));
    }

    /**
     * Une seule transaction : si le contrat est refusé, la réservation n'est pas enregistrée non plus.
     */
    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        Reservation reservation = enregistrer(requestDTO.toReservationRequest());
        Contrat contrat = contratMapper.toEntity(requestDTO.toContratRequest(reservation.getIdReservation()));
        contrat.setReservation(reservation);
        // cascade PERSIST : les paiements du contrat sont enregistrés avec lui
        reservation.setContrat(contratRepository.save(contrat));
        return reservationMapper.toResponse(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDTO> findReservationsClientVehicule(Long idClient, Long idVehicule,
                                                                       LocalDate dateMin, LocalDate dateMax) {
        if (dateMax.isBefore(dateMin)) {
            throw new IllegalArgumentException("La date maximale ne peut pas être antérieure à la date minimale");
        }
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, dateMin, dateMax).stream()
                .map(reservationMapper::toResponse)
                .toList();
    }

    private Reservation enregistrer(ReservationRequest request) {
        if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
            throw new IllegalArgumentException("La date de fin de la réservation ne peut pas être antérieure à la date de début");
        }
        Reservation reservation = reservationMapper.toEntity(request);
        reservation.setClient(findClient(request.idClient()));
        reservation.setVehicule(findVehicule(request.idVehicule()));
        if (reservation.getStatut() == null) {
            reservation.setStatut(StatutReservation.EN_ATTENTE);
        }
        return reservationRepository.save(reservation);
    }

    private Reservation findOrThrow(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESSOURCE, id));
    }

    private Client findClient(Long idClient) {
        return clientRepository.findById(idClient)
                .orElseThrow(() -> new ResourceNotFoundException("Client", idClient));
    }

    private Vehicule findVehicule(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
    }
}
