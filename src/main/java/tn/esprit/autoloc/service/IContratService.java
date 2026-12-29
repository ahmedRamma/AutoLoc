package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratRequest;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratUpdateRequest;
import tn.esprit.autoloc.web.dto.PaiementRequest;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {

    ContratDTO create(ContratRequest request);

    ContratDTO findById(Long id);

    List<ContratDTO> findAll();

    ContratDTO update(Long id, ContratUpdateRequest request);

    void deleteById(Long id);

    ContratDTO addPaiement(Long idContrat, PaiementRequest request);

    ContratDTO removePaiement(Long idContrat, Long idPaiement);

    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);

    List<ContratDTO> findContratsClient(String nom, String prenom);

    List<ContratDTO> findContratsArrivantAEcheance(long heures);
}
