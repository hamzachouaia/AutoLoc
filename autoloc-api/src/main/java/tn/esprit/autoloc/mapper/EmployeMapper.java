package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;

import java.util.List;

@Component
public class EmployeMapper {

    public EmployeDTO toDto(Employe e) {
        if (e == null) {
            return null;
        }
        EmployeDTO dto = new EmployeDTO();
        dto.setIdEmploye(e.getIdEmploye());
        dto.setNom(e.getNom());
        dto.setPrenom(e.getPrenom());
        dto.setRole(e.getRole());
        if (e.getAgence() != null) {
            dto.setIdAgence(e.getAgence().getIdAgence());
        }
        return dto;
    }

    public Employe toEntity(EmployeDTO dto) {
        if (dto == null) {
            return null;
        }
        Employe e = new Employe();
        e.setIdEmploye(dto.getIdEmploye());
        e.setNom(dto.getNom());
        e.setPrenom(dto.getPrenom());
        e.setRole(dto.getRole());
        if (dto.getIdAgence() != null) {
            Agence agence = new Agence();
            agence.setIdAgence(dto.getIdAgence());
            e.setAgence(agence);
        }
        return e;
    }

    public List<EmployeDTO> toDtoList(List<Employe> employes) {
        return employes.stream().map(this::toDto).toList();
    }
}