package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private static final String TIMEZONE = "Africa/Tunis";

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    // Every day at 01:00
    @Scheduled(cron = "0 0 1 * * *", zone = TIMEZONE)
    @Transactional
    public void closeEndedRentals() {
        LocalDate today = LocalDate.now(ZoneId.of(TIMEZONE));
        List<Reservation> endedRentals =
                reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, today);

        int releasedVehicles = 0;
        for (Reservation reservation : endedRentals) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                vehiculeRepository.save(vehicule);
                releasedVehicles++;
            }
        }
        reservationRepository.saveAll(endedRentals);

        log.info("Rental closing: {} reservation(s) set to TERMINEE, {} vehicle(s) set to DISPONIBLE",
                endedRentals.size(), releasedVehicles);
    }
}