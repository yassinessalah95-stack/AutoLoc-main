package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.IContratRepository;

/** Service planifie : identifie chaque jour ouvre les contrats qui arrivent a echeance sous 48 heures. */
@Service
@RequiredArgsConstructor
@Slf4j
public class ContratEcheanceSchedulerService {

    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");
    private static final String CRON_7H_JOURS_OUVRES = "0 0 7 * * MON-FRI";
    private static final int DELAI_JOURS = 2; // 48 heures

    private final IContratRepository contratRepository;

    /** Seconde minute heure jour-du-mois mois jour-de-semaine : 07h00, du lundi au vendredi. */
    @Scheduled(cron = CRON_7H_JOURS_OUVRES, zone = "Africa/Tunis")
    public void verifierContratsArrivantAEcheance() {
        List<Contrat> contrats = identifierContratsEcheance();
        if (contrats.isEmpty()) {
            log.info("Aucun contrat n'arrive a echeance dans les 48 prochaines heures");
            return;
        }
        log.warn("{} contrat(s) arrive(nt) a echeance dans les 48 prochaines heures", contrats.size());
        contrats.forEach(c -> log.warn("Contrat {} : fin de location le {}",
                c.getIdContrat(), c.getReservation().getDateFin()));
    }

    /** Contrats valides dont la reservation confirmee se termine entre aujourd'hui et J+2 inclus. */
    @Transactional(readOnly = true)
    public List<Contrat> identifierContratsEcheance() {
        LocalDate aujourdhui = LocalDate.now(TUNIS);
        return contratRepository.findEcheantEntre(
                StatutReservation.CONFIRMEE, aujourdhui, aujourdhui.plusDays(DELAI_JOURS));
    }
}
