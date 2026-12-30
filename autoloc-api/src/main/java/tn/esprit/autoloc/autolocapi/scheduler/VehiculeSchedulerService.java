package tn.esprit.autoloc.autolocapi.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.Reservation;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;
import tn.esprit.autoloc.autolocapi.repository.IVehiculeRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Service planifié pour gérer automatiquement le statut des véhicules et des réservations.
 * S'exécute tous les jours à 1h00 du matin.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private final IVehiculeRepository vehiculeRepository;
    private final IReservationRepository reservationRepository;

    /**
     * Remet le statut des véhicules à DISPONIBLE à la fin d'une location
     * et ferme le statut des réservations (TERMINEE).
     * 
     * Cron expression: "0 0 1 * * *" signifie:
     * - Seconde: 0
     * - Minute: 0
     * - Heure: 1
     * - Jour du mois: * (tous les jours)
     * - Mois: * (tous les mois)
     * - Jour de la semaine: * (tous les jours de la semaine)
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void libererVehiculesEtTerminerReservations() {
        log.info("=== Début de la libération des véhicules et clôture des réservations ===");
        
        LocalDate aujourdhui = LocalDate.now();
        
        // Récupérer toutes les réservations confirmées dont la date de fin est passée
        List<Reservation> reservationsATerminer = reservationRepository.findAll().stream()
                .filter(reservation -> reservation.getStatut() == StatutReservation.CONFIRMEE)
                .filter(reservation -> reservation.getDateFin() != null)
                .filter(reservation -> reservation.getDateFin().isBefore(aujourdhui))
                .toList();
        
        if (reservationsATerminer.isEmpty()) {
            log.info("Aucune réservation à terminer aujourd'hui.");
        } else {
            log.info("Traitement de {} réservation(s) terminée(s):", reservationsATerminer.size());
            
            int vehiculesLiberes = 0;
            int reservationsTerminees = 0;
            
            for (Reservation reservation : reservationsATerminer) {
                // Changer le statut de la réservation à TERMINEE
                reservation.setStatut(StatutReservation.TERMINEE);
                reservationRepository.save(reservation);
                reservationsTerminees++;
                
                log.info("  - Réservation ID: {} | Date fin: {} | Statut: TERMINEE",
                        reservation.getIdReservation(),
                        reservation.getDateFin());
                
                // Libérer le véhicule associé
                Vehicule vehicule = reservation.getVehicule();
                // Un véhicule en maintenance, ou déjà reparti en location, n'est pas libéré
                if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE
                        && !reservationRepository.existsLocationEnCours(vehicule.getIdVehicule(), aujourdhui)) {
                    StatutVehicule ancienStatut = vehicule.getStatut();
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);
                    vehiculesLiberes++;
                    
                    log.info("    → Véhicule ID: {} | Immatriculation: {} | Statut: {} → DISPONIBLE",
                            vehicule.getIdVehicule(),
                            vehicule.getImmatriculation(),
                            ancienStatut);
                }
            }
            
            log.info("✅ Résumé: {} réservation(s) terminée(s), {} véhicule(s) libéré(s)",
                    reservationsTerminees, vehiculesLiberes);
        }
        
        log.info("=== Fin de la libération des véhicules et clôture des réservations ===");
    }
}
