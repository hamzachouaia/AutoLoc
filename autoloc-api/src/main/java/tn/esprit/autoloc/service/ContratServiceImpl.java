package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;

    @Override
    public Contrat create(Contrat contrat) {
        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant");
        }
        verifierMontant(contrat);
        return contratRepository.save(contrat);
    }

    @Override
    public Contrat findById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    @Override
    public List<Contrat> findByClientNomPrenom(String nom, String prenom) {
        return contratRepository.findByReservation_Client_NomAndReservation_Client_Prenom(nom, prenom);
    }

    @Override
    public List<Contrat> findEcheancesDansHeures(long heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être strictement positif");
        }
        LocalDateTime maintenant = LocalDateTime.now();
        LocalDateTime limite = maintenant.plusHours(heures);
        LocalDate dateMin = maintenant.toLocalDate();
        if (!maintenant.toLocalTime().equals(LocalTime.MIDNIGHT)) {
            dateMin = dateMin.plusDays(1);
        }
        LocalDate dateMax = limite.toLocalDate();
        if (dateMin.isAfter(dateMax)) {
            return List.of();
        }
        return contratRepository.findEcheancesEntre(dateMin, dateMax);
    }

    @Override
    public Contrat update(Long id, Contrat contrat) {
        verifierMontant(contrat);
        Contrat existant = findById(id);
        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.isValide());
        existant.setReservation(contrat.getReservation());
        return contratRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!contratRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contrat", id);
        }
        contratRepository.deleteById(id);
    }

    private void verifierMontant(Contrat contrat) {
        BigDecimal montant = contrat.getMontantTotal();
        if (montant == null || montant.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Le montant total du contrat ne doit pas être négatif");
        }
    }
}