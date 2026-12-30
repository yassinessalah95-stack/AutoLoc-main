package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.autolocapi.domain.StatutReservation;
import tn.esprit.autoloc.autolocapi.domain.StatutVehicule;
import tn.esprit.autoloc.autolocapi.domain.Vehicule;
import tn.esprit.autoloc.autolocapi.exception.ConflictException;
import tn.esprit.autoloc.autolocapi.repository.IReservationRepository;

import java.time.LocalDate;

/** Règles communes à toutes les créations et modifications de réservation. */
@Component
@RequiredArgsConstructor
public class DisponibiliteVehiculeValidator {

    private final IReservationRepository reservationRepository;

    public void verifierDates(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
    }

    /** Refuse un véhicule en maintenance ou déjà réservé. Une réservation annulée ou terminée ne bloque rien. */
    public void verifierDisponibilite(Vehicule vehicule, LocalDate dateDebut, LocalDate dateFin,
                                      StatutReservation statut, Long idReservationExclue) {
        if (statut == StatutReservation.ANNULEE || statut == StatutReservation.TERMINEE) {
            return;
        }
        // Une réservation existante reste modifiable même si son véhicule est passé en maintenance
        if (idReservationExclue == null && vehicule.getStatut() == StatutVehicule.MAINTENANCE) {
            throw new ConflictException("Le véhicule est en maintenance");
        }
        if (reservationRepository.existsChevauchement(
                vehicule.getIdVehicule(), dateDebut, dateFin, idReservationExclue)) {
            throw new ConflictException("Le véhicule est déjà réservé sur cette période");
        }
    }
}
