package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ContratDTO;

import java.util.List;

@Component
public class ContratMapper {

    public ContratDTO toDto(Contrat c) {
        if (c == null) {
            return null;
        }
        ContratDTO dto = new ContratDTO();
        dto.setIdContrat(c.getIdContrat());
        dto.setDateSignature(c.getDateSignature());
        dto.setMontantTotal(c.getMontantTotal());
        dto.setValide(c.isValide());
        if (c.getReservation() != null) {
            dto.setIdReservation(c.getReservation().getIdReservation());
        }
        return dto;
    }

    public Contrat toEntity(ContratDTO dto) {
        if (dto == null) {
            return null;
        }
        Contrat c = new Contrat();
        c.setIdContrat(dto.getIdContrat());
        c.setDateSignature(dto.getDateSignature());
        c.setMontantTotal(dto.getMontantTotal());
        c.setValide(Boolean.TRUE.equals(dto.getValide()));
        if (dto.getIdReservation() != null) {
            Reservation r = new Reservation();
            r.setIdReservation(dto.getIdReservation());
            c.setReservation(r);
        }
        return c;
    }

    public List<ContratDTO> toDtoList(List<Contrat> contrats) {
        return contrats.stream().map(this::toDto).toList();
    }
}