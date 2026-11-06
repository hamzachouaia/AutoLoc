package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;

import java.util.List;

@Component
public class MaintenanceMapper {

    public MaintenanceDTO toDto(Maintenance m) {
        if (m == null) {
            return null;
        }
        MaintenanceDTO dto = new MaintenanceDTO();
        dto.setIdMaintenance(m.getIdMaintenance());
        dto.setDateDebut(m.getDateDebut());
        dto.setDateFin(m.getDateFin());
        dto.setDescription(m.getDescription());
        if (m.getVehicule() != null) {
            dto.setIdVehicule(m.getVehicule().getIdVehicule());
        }
        return dto;
    }

    public Maintenance toEntity(MaintenanceDTO dto) {
        if (dto == null) {
            return null;
        }
        Maintenance m = new Maintenance();
        m.setIdMaintenance(dto.getIdMaintenance());
        m.setDateDebut(dto.getDateDebut());
        m.setDateFin(dto.getDateFin());
        m.setDescription(dto.getDescription());
        if (dto.getIdVehicule() != null) {
            Vehicule v = new Vehicule();
            v.setIdVehicule(dto.getIdVehicule());
            m.setVehicule(v);
        }
        return m;
    }

    public List<MaintenanceDTO> toDtoList(List<Maintenance> maintenances) {
        return maintenances.stream().map(this::toDto).toList();
    }
}