package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private static final String TIMEZONE = "Africa/Tunis";
    private static final int EXPIRATION_WINDOW_DAYS = 2;

    private final IContratRepository contratRepository;

    // Every day at 07:00
    @Scheduled(cron = "0 0 7 * * *", zone = TIMEZONE)
    @Transactional(readOnly = true)
    public void logContractsExpiringSoon() {
        List<Contrat> expiring = findContractsExpiringWithin48Hours();

        if (expiring.isEmpty()) {
            log.info("Contract expiration check: no contract expires within 48 hours");
            return;
        }

        log.info("Contract expiration check: {} contract(s) expire within 48 hours", expiring.size());
        for (Contrat contrat : expiring) {
            log.info("Contract {} (amount {}) ends on {}",
                    contrat.getIdContrat(),
                    contrat.getMontantTotal(),
                    contrat.getReservation().getDateFin());
        }
    }

    public List<Contrat> findContractsExpiringWithin48Hours() {
        LocalDate today = LocalDate.now(ZoneId.of(TIMEZONE));
        LocalDate limit = today.plusDays(EXPIRATION_WINDOW_DAYS);
        return contratRepository.findByValideTrueAndReservationDateFinBetween(today, limit);
    }
}