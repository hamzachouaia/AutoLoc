package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;

import java.util.List;

@Component
public class PaiementMapper {

    public PaiementDTO toDto(Paiement p) {
        if (p == null) {
            return null;
        }
        PaiementDTO dto = new PaiementDTO();
        dto.setIdPaiement(p.getIdPaiement());
        dto.setMontant(p.getMontant());
        dto.setDatePaiement(p.getDatePaiement());
        dto.setModePaiement(p.getModePaiement());
        if (p.getContrat() != null) {
            dto.setIdContrat(p.getContrat().getIdContrat());
        }
        return dto;
    }

    public List<PaiementDTO> toDtoList(List<Paiement> paiements) {
        return paiements.stream().map(this::toDto).toList();
    }
}