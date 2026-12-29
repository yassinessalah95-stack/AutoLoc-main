package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.Reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IContratRepository extends JpaRepository<Contrat, Long> {
    Optional<Contrat> findByReservation(Reservation reservation);

    List<Contrat> findByReservation_Client_NomAndReservation_Client_Prenom(String nom, String prenom);

    @Query("""
            SELECT c FROM Contrat c JOIN c.reservation r
            WHERE c.valide = true AND r.dateFin >= :dateDebut AND r.dateFin < :dateFinExclusive
            ORDER BY r.dateFin, c.idContrat
            """)
    List<Contrat> findArrivantAEcheance(@Param("dateDebut") LocalDate dateDebut,
                                       @Param("dateFinExclusive") LocalDate dateFinExclusive);
}
