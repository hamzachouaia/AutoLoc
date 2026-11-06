package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ReservationDTO;

import java.util.List;

@Component
public class ReservationMapper {

    public ReservationDTO toDto(Reservation r) {
        if (r == null) {
            return null;
        }
        ReservationDTO dto = new ReservationDTO();
        dto.setIdReservation(r.getIdReservation());
        dto.setDateDebut(r.getDateDebut());
        dto.setDateFin(r.getDateFin());
        dto.setStatut(r.getStatut());
        if (r.getVehicule() != null) {
            dto.setIdVehicule(r.getVehicule().getIdVehicule());
        }
        if (r.getClient() != null) {
            dto.setIdClient(r.getClient().getIdClient());
        }
        return dto;
    }

    public Reservation toEntity(ReservationDTO dto) {
        if (dto == null) {
            return null;
        }
        Reservation r = new Reservation();
        r.setIdReservation(dto.getIdReservation());
        r.setDateDebut(dto.getDateDebut());
        r.setDateFin(dto.getDateFin());
        r.setStatut(dto.getStatut());
        if (dto.getIdVehicule() != null) {
            Vehicule v = new Vehicule();
            v.setIdVehicule(dto.getIdVehicule());
            r.setVehicule(v);
        }
        if (dto.getIdClient() != null) {
            Client c = new Client();
            c.setIdClient(dto.getIdClient());
            r.setClient(c);
        }
        return r;
    }

    public List<ReservationDTO> toDtoList(List<Reservation> reservations) {
        return reservations.stream().map(this::toDto).toList();
    }
}