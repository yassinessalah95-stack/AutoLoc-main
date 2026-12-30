package tn.esprit.autoloc.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.autolocapi.domain.Client;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClient(Client client);
    List<Reservation> findByVehicule(Vehicule vehicule);
    List<Reservation> findByStatut(StatutReservation statut);

    List<Reservation> findByClient_IdClientAndVehicule_IdVehiculeAndDateFinBetweenOrderByDateFinDesc(
            Long clientId, Long vehiculeId, LocalDate dateFinMin, LocalDate dateFinMax);
    
    @Query("SELECT r FROM Reservation r WHERE r.client = :client AND r.statut = :statut")
    List<Reservation> findByClientAndStatut(Client client, StatutReservation statut);
    
    /**
     * Vrai si une autre réservation en attente ou confirmée du véhicule chevauche la période (bornes incluses).
     * {@code idExclu} : réservation à ignorer lors d'une modification, ou null.
     */
    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.vehicule.idVehicule = :idVehicule
              AND r.statut IN (tn.esprit.autoloc.autolocapi.domain.StatutReservation.EN_ATTENTE,
                               tn.esprit.autoloc.autolocapi.domain.StatutReservation.CONFIRMEE)
              AND r.dateDebut <= :dateFin AND r.dateFin >= :dateDebut
              AND (:idExclu IS NULL OR r.idReservation <> :idExclu)
            """)
    boolean existsChevauchement(@Param("idVehicule") Long idVehicule,
                                @Param("dateDebut") LocalDate dateDebut,
                                @Param("dateFin") LocalDate dateFin,
                                @Param("idExclu") Long idExclu);

    /** Vrai si le véhicule a une location confirmée en cours à la date donnée. */
    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.vehicule.idVehicule = :idVehicule
              AND r.statut = tn.esprit.autoloc.autolocapi.domain.StatutReservation.CONFIRMEE
              AND r.dateDebut <= :jour AND r.dateFin >= :jour
            """)
    boolean existsLocationEnCours(@Param("idVehicule") Long idVehicule, @Param("jour") LocalDate jour);

    /** Réservations de ces dates qui n'ont pas encore de contrat. */
    @Query("""
            SELECT r FROM Reservation r
            WHERE r.dateDebut = :dateDebut AND r.dateFin = :dateFin
              AND NOT EXISTS (SELECT c.idContrat FROM Contrat c WHERE c.reservation = r)
            """)
    List<Reservation> findSansContrat(@Param("dateDebut") LocalDate dateDebut, @Param("dateFin") LocalDate dateFin);
}
