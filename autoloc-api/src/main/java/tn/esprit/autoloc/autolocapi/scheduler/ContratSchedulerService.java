package tn.esprit.autoloc.autolocapi.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.autolocapi.domain.Contrat;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.repository.IContratRepository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service planifié pour identifier les contrats arrivant à échéance sous 48 heures.
 * S'exécute tous les jours de la semaine à 7h00 du matin.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Identifie les contrats arrivant à échéance dans les prochaines 48 heures.
     * Cron expression: "0 0 7 * * MON-FRI" signifie:
     * - Seconde: 0
     * - Minute: 0
     * - Heure: 7
     * - Jour du mois: * (tous les jours)
     * - Mois: * (tous les mois)
     * - Jour de la semaine: MON-FRI (lundi à vendredi)
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    public void verifierContratsExpireSous48h() {
        log.info("=== Début de la vérification des contrats expirant sous 48h ===");
        
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dans48h = aujourdhui.plusDays(2);
        
        // Récupérer tous les contrats actifs
        List<Contrat> tousLesContrats = contratRepository.findAll();
        
        // Filtrer les contrats dont la réservation expire dans les 48 prochaines heures
        List<Contrat> contratsExpireSous48h = tousLesContrats.stream()
                .filter(Contrat::isValide)
                .filter(contrat -> contrat.getReservation() != null)
                .filter(contrat -> contrat.getReservation().getStatut() == StatutReservation.CONFIRMEE)
                .filter(contrat -> contrat.getReservation().getDateFin() != null)
                .filter(contrat -> {
                    LocalDate dateFin = contrat.getReservation().getDateFin();
                    // Le contrat expire entre maintenant et dans 48h
                    return !dateFin.isBefore(aujourdhui) && !dateFin.isAfter(dans48h);
                })
                .toList();
        
        if (contratsExpireSous48h.isEmpty()) {
            log.info("Aucun contrat n'expire dans les 48 prochaines heures.");
        } else {
            log.warn("⚠️ {} contrat(s) expire(nt) dans les 48 prochaines heures:", contratsExpireSous48h.size());
            
            for (Contrat contrat : contratsExpireSous48h) {
                LocalDate dateFin = contrat.getReservation().getDateFin();
                long joursRestants = ChronoUnit.DAYS.between(aujourdhui, dateFin);
                log.warn("  - Contrat ID: {} | Date fin réservation: {} | Jours restants: {} | Réservation ID: {}",
                        contrat.getIdContrat(),
                        dateFin,
                        joursRestants,
                        contrat.getReservation().getIdReservation());
            }
        }
        
        log.info("=== Fin de la vérification des contrats ===");
    }
}
