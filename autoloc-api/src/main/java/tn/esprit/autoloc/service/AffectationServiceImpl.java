package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationResponseMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AffectationServiceImpl implements IAffectationService {

    private static final String VEHICLE_NOT_FOUND = "Vehicle not found: ";
    private static final String CLIENT_NOT_FOUND = "Client not found: ";

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    private final ReservationResponseMapper reservationResponseMapper;
    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + idReservation));

        List<Client> clients = clientRepository.findByNomAndPrenom(nom, prenom);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException(CLIENT_NOT_FOUND + nom + " " + prenom);
        }
        if (clients.size() > 1) {
            throw new IllegalArgumentException("Several clients match: " + nom + " " + prenom);
        }

        reservation.setClient(clients.get(0));
        return reservationResponseMapper.toDto(reservationRepository.save(reservation));
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICLE_NOT_FOUND + idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found: " + idEquipement));

        equipement.setVehicule(vehicule);
        equipementRepository.save(equipement);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(VEHICLE_NOT_FOUND + immatriculation));

        List<Maintenance> maintenances = maintenanceRepository.findByDescription(description);
        if (maintenances.isEmpty()) {
            throw new ResourceNotFoundException("Maintenance not found: " + description);
        }
        if (maintenances.size() > 1) {
            throw new IllegalArgumentException("Several maintenances match: " + description);
        }

        Maintenance maintenance = maintenances.get(0);
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null) {
            throw new IllegalArgumentException("Signature date is required");
        }
        validatePeriod(dateDebut, dateFin);

        Reservation reservation = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin).stream()
                .filter(r -> r.getContrat() == null)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No reservation without contract found for the period " + dateDebut + " - " + dateFin));

        return contratMapper.toDto(createContrat(reservation, dateSignature));
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        validatePeriod(requestDTO.getDateDebut(), requestDTO.getDateFin());

        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getIdVehicule())
                .orElseThrow(() -> new ResourceNotFoundException(VEHICLE_NOT_FOUND + requestDTO.getIdVehicule()));
        Client client = clientRepository.findById(requestDTO.getIdClient())
                .orElseThrow(() -> new ResourceNotFoundException(CLIENT_NOT_FOUND + requestDTO.getIdClient()));

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);
        reservation.setClient(client);
        Reservation saved = reservationRepository.save(reservation);

        createContrat(saved, requestDTO.getDateSignature());
        return reservationResponseMapper.toDto(saved);
    }

    private Contrat createContrat(Reservation reservation, LocalDate dateSignature) {
        Vehicule vehicule = reservation.getVehicule();
        if (vehicule == null) {
            throw new IllegalArgumentException("The reservation has no vehicle: the contract amount cannot be computed");
        }

        long days = Math.max(1L, ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()));

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(days)));
        contrat.setValide(true);
        contrat.setReservation(reservation);

        Contrat saved = contratRepository.save(contrat);
        reservation.setContrat(saved);
        return saved;
    }

    private void validatePeriod(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Start date and end date are required");
        }
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
    }
}