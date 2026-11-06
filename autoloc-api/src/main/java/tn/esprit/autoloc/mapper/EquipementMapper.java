package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.EquipementDTO;

import java.util.List;

@Component
public class EquipementMapper {

    public EquipementDTO toDto(Equipement e) {
        if (e == null) {
            return null;
        }
        EquipementDTO dto = new EquipementDTO();
        dto.setIdEquipement(e.getIdEquipement());
        dto.setLibelle(e.getLibelle());
        if (e.getVehicule() != null) {
            dto.setIdVehicule(e.getVehicule().getIdVehicule());
        }
        return dto;
    }

    public Equipement toEntity(EquipementDTO dto) {
        if (dto == null) {
            return null;
        }
        Equipement e = new Equipement();
        e.setIdEquipement(dto.getIdEquipement());
        e.setLibelle(dto.getLibelle());
        if (dto.getIdVehicule() != null) {
            Vehicule v = new Vehicule();
            v.setIdVehicule(dto.getIdVehicule());
            e.setVehicule(v);
        }
        return e;
    }

    public List<EquipementDTO> toDtoList(List<Equipement> equipements) {
        return equipements.stream().map(this::toDto).toList();
    }
}