package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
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

/** Service planifie : cloture chaque nuit les locations terminees et libere les vehicules. */
@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeSchedulerService {

    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    /** Tous les jours a 01h00 : reservation -> TERMINEE, vehicule loue -> DISPONIBLE. */
    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdhui = LocalDate.now(TUNIS);
        List<Reservation> terminees = reservationRepository
                .findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdhui);

        int vehiculesLiberes = 0;
        for (Reservation reservation : terminees) {
            reservation.setStatut(StatutReservation.TERMINEE);
            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null && libererSiPossible(vehicule, aujourdhui)) {
                vehiculesLiberes++;
            }
        }
        log.info("{} location(s) cloturee(s), {} vehicule(s) remis a DISPONIBLE",
                terminees.size(), vehiculesLiberes);
    }

    /**
     * Remet le vehicule a DISPONIBLE s'il est loue et n'a pas une autre location confirmee en cours.
     * Un vehicule en MAINTENANCE n'est jamais modifie.
     */
    private boolean libererSiPossible(Vehicule vehicule, LocalDate aujourdhui) {
        if (vehicule.getStatut() != StatutVehicule.LOUE) {
            return false;
        }
        boolean autreLocationEnCours = reservationRepository.existsChevauchement(
                vehicule.getIdVehicule(), List.of(StatutReservation.CONFIRMEE), aujourdhui, aujourdhui);
        if (autreLocationEnCours) {
            return false;
        }
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(vehicule);
        return true;
    }
}
