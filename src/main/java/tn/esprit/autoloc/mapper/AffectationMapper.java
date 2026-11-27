package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

@Component
public class AffectationMapper {

    public EquipementDTO toEquipementDTO(Equipement equipement) {
        return new EquipementDTO(equipement.getIdEquipement(), equipement.getLibelle());
    }

    public VehiculeDTO toVehiculeDTO(Vehicule v) {
        return new VehiculeDTO(v.getIdVehicule(), v.getImmatriculation(), v.getMarque(), v.getModele(),
                v.getCategorie(), v.getTarifJournalier(), v.getStatut(),
                v.getAgence() == null ? null : v.getAgence().getIdAgence(),
                v.getEquipements().stream().map(this::toEquipementDTO).toList());
    }

    public ContratDTO toContratDTO(Contrat c) {
        return new ContratDTO(c.getIdContrat(), c.getDateSignature(), c.getMontantTotal(), c.isValide(),
                c.getReservation() == null ? null : c.getReservation().getIdReservation());
    }

    public ReservationResponseDTO toReservationResponseDTO(Reservation r) {
        Vehicule v = r.getVehicule();
        Client c = r.getClient();
        return new ReservationResponseDTO(r.getIdReservation(), r.getDateDebut(), r.getDateFin(), r.getStatut(),
                v == null ? null : v.getIdVehicule(), v == null ? null : v.getImmatriculation(),
                c == null ? null : c.getIdClient(), c == null ? null : c.getNom(), c == null ? null : c.getPrenom(),
                r.getContrat() == null ? null : toContratDTO(r.getContrat()));
    }
}
