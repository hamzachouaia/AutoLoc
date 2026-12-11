package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.CategorieVehicule;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    Vehicule create(Vehicule vehicule);
    Vehicule findById(Long id);
    List<Vehicule> findAll();

    List<Vehicule> findDisponiblesPourPeriode(
            String ville, CategorieVehicule categorie, LocalDate dateDebut, LocalDate dateFin);

    Vehicule update(Long id, Vehicule vehicule);

    void deleteById(Long id);
}