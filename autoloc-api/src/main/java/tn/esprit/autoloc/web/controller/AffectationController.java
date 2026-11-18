package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IAffectationService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.time.LocalDate;

@Tag(name = "Assignments", description = "Assignment services between entities")
@RestController
@RequestMapping("/api/affectations")
@RequiredArgsConstructor
public class AffectationController {

    private final IAffectationService affectationService;

    @Operation(summary = "Assign a reservation to a client (by last name and first name)")
    @ApiResponse(responseCode = "200", description = "Reservation assigned")
    @ApiResponse(responseCode = "404", description = "Reservation or client not found")
    @PutMapping("/reservations/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(@PathVariable("idReservation") Long idReservation,
                                                             @RequestParam("nom") String nom,
                                                             @RequestParam("prenom") String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Assign an equipment to a vehicle")
    @ApiResponse(responseCode = "200", description = "Equipment assigned")
    @ApiResponse(responseCode = "404", description = "Vehicle or equipment not found")
    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(@PathVariable("idVehicule") Long idVehicule,
                                                   @PathVariable("idEquipement") Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Assign a maintenance (by description) to a vehicle (by registration number)")
    @ApiResponse(responseCode = "200", description = "Maintenance assigned")
    @ApiResponse(responseCode = "404", description = "Maintenance or vehicle not found")
    @PutMapping("/maintenances/vehicule")
    public VehiculeDTO affecterMaintenanceAvehicule(@RequestParam("description") String description,
                                                    @RequestParam("immatriculation") String immatriculation) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @Operation(summary = "Create a contract for the reservation matching the given period")
    @ApiResponse(responseCode = "201", description = "Contract created")
    @ApiResponse(responseCode = "400", description = "Invalid dates")
    @ApiResponse(responseCode = "404", description = "No reservation without contract for this period")
    @PostMapping("/contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam("dateSignature") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Create a reservation and its contract in one operation")
    @ApiResponse(responseCode = "201", description = "Reservation and contract created")
    @ApiResponse(responseCode = "400", description = "Invalid data")
    @ApiResponse(responseCode = "404", description = "Vehicle or client not found")
    @PostMapping("/reservations-contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}