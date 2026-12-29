package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    /** Reservations des dates indiquees qui n'ont pas encore de contrat. */
    @Query("""
            select r from Reservation r
            where r.dateDebut = :debut and r.dateFin = :fin
              and not exists (select c.idContrat from Contrat c where c.reservation = r)
            """)
    List<Reservation> findSansContrat(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    /** Vrai si le vehicule a deja une reservation (parmi les statuts donnes) qui chevauche la periode. */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.vehicule.idVehicule = :idVehicule
              and r.statut in :statuts
              and r.dateDebut <= :fin and r.dateFin >= :debut
            """)
    boolean existsChevauchement(@Param("idVehicule") Long idVehicule,
                                @Param("statuts") List<StatutReservation> statuts,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin);
    /** Reservations du statut donne dont la date de fin est strictement anterieure a la date indiquee. */
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);
}
