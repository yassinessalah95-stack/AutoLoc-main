package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    /** Contrats valides dont la reservation (statut donne) se termine entre les deux dates incluses. */
    @Query("""
            select c from Contrat c
            join fetch c.reservation r
            where c.valide = true
              and r.statut = :statut
              and r.dateFin between :debut and :fin
            order by r.dateFin
            """)
    List<Contrat> findEcheantEntre(@Param("statut") StatutReservation statut,
                                   @Param("debut") LocalDate debut,
                                   @Param("fin") LocalDate fin);
}