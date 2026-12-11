package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {

    Agence create(Agence agence);

    Agence findById(Long id);

    List<Agence> findAll();

    List<Agence> findWithContratMontantSuperieur(BigDecimal montant);

    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();

    Agence update(Long id, Agence agence);

    void deleteById(Long id);
}