package tn.esprit.autoloc.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationWithContratRequestDTO {

    @NotNull(message = "Start date is required")
    private LocalDate dateDebut;

    @NotNull(message = "End date is required")
    private LocalDate dateFin;

    @NotNull(message = "Signature date is required")
    private LocalDate dateSignature;

    @NotNull(message = "Vehicle is required")
    private Long idVehicule;

    @NotNull(message = "Client is required")
    private Long idClient;

    @JsonIgnore
    @AssertTrue(message = "End date must be on or after start date")
    public boolean isPeriodeValide() {
        return dateDebut == null || dateFin == null || !dateFin.isBefore(dateDebut);
    }
}