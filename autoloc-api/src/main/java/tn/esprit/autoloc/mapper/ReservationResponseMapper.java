package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Component
public class ReservationResponseMapper {

    public ReservationResponseDTO toDto(Reservation r) {
        if (r == null) {
            return null;
        }
        ReservationResponseDTO dto = new ReservationResponseDTO();
        dto.setIdReservation(r.getIdReservation());
        dto.setDateDebut(r.getDateDebut());
        dto.setDateFin(r.getDateFin());
        dto.setStatut(r.getStatut());
        if (r.getVehicule() != null) {
            dto.setIdVehicule(r.getVehicule().getIdVehicule());
            dto.setImmatriculation(r.getVehicule().getImmatriculation());
        }
        if (r.getClient() != null) {
            dto.setIdClient(r.getClient().getIdClient());
            dto.setNomClient(r.getClient().getNom());
            dto.setPrenomClient(r.getClient().getPrenom());
        }
        if (r.getContrat() != null) {
            dto.setIdContrat(r.getContrat().getIdContrat());
        }
        return dto;
    }
}