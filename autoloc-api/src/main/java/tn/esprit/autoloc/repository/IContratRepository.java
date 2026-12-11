package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    List<Contrat> findByValideTrueAndReservationDateFinBetween(LocalDate from, LocalDate to);

    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);

    @Query("""
            SELECT c FROM Contrat c
            JOIN c.reservation r
            WHERE FUNCTION('TIMESTAMP', r.dateFin) > :maintenant
              AND FUNCTION('TIMESTAMP', r.dateFin) <= :limite
            ORDER BY r.dateFin ASC
            """)
    List<Contrat> findEcheancesEntre(
            @Param("maintenant") LocalDateTime maintenant,
            @Param("limite") LocalDateTime limite);
}