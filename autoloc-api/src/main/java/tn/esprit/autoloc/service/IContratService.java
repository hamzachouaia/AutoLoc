package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Contrat;

import java.util.List;

public interface IContratService {

    Contrat create(Contrat contrat);

    Contrat findById(Long id);

    List<Contrat> findAll();

    List<Contrat> findByClientNomPrenom(String nom, String prenom);

    List<Contrat> findEcheancesDansHeures(long heures);

    Contrat update(Long id, Contrat contrat);

    void deleteById(Long id);
}