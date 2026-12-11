package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {

    Reservation create(Reservation reservation);

    Reservation findById(Long id);

    List<Reservation> findAll();

    List<Reservation> findByClientAndVehiculeAndDateFinBetween(
            Long clientId, Long vehiculeId, LocalDate dateMin, LocalDate dateMax);

    Reservation update(Long id, Reservation reservation);

    void deleteById(Long id);
}