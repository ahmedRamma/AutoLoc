package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratUpdateRequest;
import tn.esprit.autoloc.web.dto.PaiementRequest;
import tn.esprit.autoloc.web.mapper.ContratMapper;
import tn.esprit.autoloc.web.mapper.PaiementMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Contrat est la racine de la composition Contrat <>-- Paiement :
 * les paiements sont créés et retirés uniquement à travers leur contrat.
 */
@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private static final String RESSOURCE = "Contrat";

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final ContratMapper contratMapper;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional
    public ContratDTO create(ContratRequest request) {
        Contrat contrat = contratMapper.toEntity(request);
        contrat.setReservation(reservationRepository.findById(request.idReservation())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", request.idReservation())));
        // cascade PERSIST : les paiements du contrat sont enregistrés avec lui
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public ContratDTO findById(Long id) {
        return contratMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ContratDTO update(Long id, ContratUpdateRequest request) {
        Contrat contrat = findOrThrow(id);
        // ni la réservation, ni la collection de paiements ne sont modifiées ici
        contratMapper.updateEntity(request, contrat);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException(RESSOURCE, id);
        }
        // deleteById passe par le contexte de persistance : la cascade supprime aussi les paiements
        contratRepository.deleteById(id);
    }

    @Override
    @Transactional
    public ContratDTO addPaiement(Long idContrat, PaiementRequest request) {
        Contrat contrat = findOrThrow(idContrat);
        Paiement paiement = paiementMapper.toEntity(request);
        paiement.setContrat(contrat);
        contrat.getPaiements().add(paiement);
        // flush : la cascade PERSIST insère le paiement et lui attribue son identifiant
        contratRepository.flush();
        return contratMapper.toResponse(contrat);
    }

    @Override
    @Transactional
    public ContratDTO removePaiement(Long idContrat, Long idPaiement) {
        Contrat contrat = findOrThrow(idContrat);
        boolean retire = contrat.getPaiements()
                .removeIf(paiement -> idPaiement.equals(paiement.getIdPaiement()));
        if (!retire) {
            throw new ResourceNotFoundException("Paiement", idPaiement);
        }
        // orphanRemoval = true : le paiement retiré de la liste est supprimé en base
        contratRepository.flush();
        return contratMapper.toResponse(contrat);
    }

    /**
     * Contrat est le côté propriétaire du @OneToOne (id_reservation unique) :
     * une réservation déjà liée à un autre contrat est refusée.
     */
    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        Contrat contrat = ResultatUnique.exiger(contratRepository.findByDateSignature(dateSignature),
                RESSOURCE, "la date de signature " + dateSignature);
        Reservation reservation = ResultatUnique.exiger(reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin),
                "Reservation", "la période du " + dateDebut + " au " + dateFin);
        Contrat contratActuel = reservation.getContrat();
        if (contratActuel != null && !contratActuel.getIdContrat().equals(contrat.getIdContrat())) {
            throw new IllegalArgumentException("La réservation " + reservation.getIdReservation()
                    + " est déjà liée au contrat " + contratActuel.getIdContrat());
        }
        contrat.setReservation(reservation);
        return contratMapper.toResponse(contratRepository.save(contrat));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findContratsClient(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom).stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    /**
     * L'échéance est une date (date de fin de la réservation) : on retient les contrats dont l'échéance
     * tombe entre aujourd'hui et le jour atteint dans {@code heures} heures.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> findContratsArrivantAEcheance(long heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être strictement positif");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        return contratRepository.findContratsArrivantAEcheance(maintenant.toLocalDate(),
                        maintenant.plusHours(heures).toLocalDate()).stream()
                .map(contratMapper::toResponse)
                .toList();
    }

    private Contrat findOrThrow(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESSOURCE, id));
    }
}
