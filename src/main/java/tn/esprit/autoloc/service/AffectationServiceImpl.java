package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.DuplicateResourceException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AffectationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

/** Services d'affectation : relient des entites existantes entre elles (Atelier 7). */
@Service
@RequiredArgsConstructor
@Transactional
public class AffectationServiceImpl implements IAffectationService {

    private static final ZoneId TUNIS = ZoneId.of("Africa/Tunis");
    private static final List<StatutReservation> STATUTS_ACTIFS =
            List.of(StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE);

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;
    private final AffectationMapper mapper;

    // 1. Reservation -> Client (recherche par nom et prenom)
    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        exigerTexte(nom, "Le nom du client est obligatoire");
        exigerTexte(prenom, "Le prenom du client est obligatoire");
        Reservation reservation = trouverReservation(idReservation);
        exigerModifiable(reservation);

        List<Client> clients = clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(nom.trim(), prenom.trim());
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + nom + " " + prenom);
        }
        if (clients.size() > 1) {
            throw new DuplicateResourceException("Plusieurs clients portent le nom " + nom + " " + prenom);
        }
        reservation.setClient(clients.get(0));
        return mapper.toReservationResponseDTO(reservationRepository.save(reservation));
    }

    // 2. Vehicule <-> Equipement (association plusieurs-a-plusieurs)
    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = trouverVehicule(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(idEquipement));
        if (dejaAffecte) {
            throw new DuplicateResourceException("Equipement deja affecte a ce vehicule");
        }
        vehicule.getEquipements().add(equipement);
        return mapper.toVehiculeDTO(vehiculeRepository.save(vehicule));
    }

    // 3. Maintenance -> Vehicule (recherche par immatriculation)
    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        exigerTexte(description, "La description de la maintenance est obligatoire");
        exigerTexte(immatriculation, "L'immatriculation est obligatoire");
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vehicule introuvable avec l'immatriculation " + immatriculation));
        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new IllegalStateException("Un vehicule loue ne peut pas etre mis en maintenance");
        }

        LocalDate aujourdhui = LocalDate.now(TUNIS);
        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description.trim());
        maintenance.setDateDebut(aujourdhui);
        maintenance.setDateFin(aujourdhui); // dates obligatoires en base : fin provisoire = jour de debut
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        return mapper.toVehiculeDTO(vehiculeRepository.save(vehicule));
    }

    // 4. Contrat -> Reservation (reservation identifiee par ses dates, sans contrat)
    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateSignature == null) {
            throw new IllegalArgumentException("La date de signature est obligatoire");
        }
        verifierDates(dateDebut, dateFin);

        List<Reservation> candidates = reservationRepository.findSansContrat(dateDebut, dateFin);
        if (candidates.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Aucune reservation sans contrat du " + dateDebut + " au " + dateFin);
        }
        if (candidates.size() > 1) {
            throw new DuplicateResourceException("Plusieurs reservations sans contrat du " + dateDebut
                    + " au " + dateFin + " : utiliser la creation reservation + contrat");
        }
        Reservation reservation = candidates.get(0);
        exigerModifiable(reservation);

        Contrat contrat = creerContrat(reservation, dateSignature, null);
        reservation.setContrat(contrat);
        if (reservation.getStatut() == StatutReservation.EN_ATTENTE) {
            reservation.setStatut(StatutReservation.CONFIRMEE);
            reservationRepository.save(reservation);
        }
        return mapper.toContratDTO(contrat);
    }

    // 5. Reservation + Contrat dans une seule transaction (tout ou rien)
    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        verifierDates(requestDTO.dateDebut(), requestDTO.dateFin());
        Client client = clientRepository.findById(requestDTO.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.clientId()));
        Vehicule vehicule = trouverVehicule(requestDTO.vehiculeId());

        if (vehicule.getStatut() == StatutVehicule.MAINTENANCE) {
            throw new IllegalStateException("Le vehicule est en maintenance");
        }
        if (reservationRepository.existsChevauchement(vehicule.getIdVehicule(), STATUTS_ACTIFS,
                requestDTO.dateDebut(), requestDTO.dateFin())) {
            throw new IllegalStateException("Le vehicule est deja reserve sur cette periode");
        }

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation = reservationRepository.save(reservation);

        Contrat contrat = creerContrat(reservation, requestDTO.dateSignature(), requestDTO.montantTotal());
        reservation.setContrat(contrat);
        return mapper.toReservationResponseDTO(reservation);
    }

    // ---------- methodes privees ----------

    private Contrat creerContrat(Reservation reservation, LocalDate dateSignature, BigDecimal montantSaisi) {
        Contrat contrat = new Contrat();
        contrat.setReservation(reservation);
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantSaisi != null ? montantSaisi : calculerMontant(reservation));
        contrat.setValide(true);
        return contratRepository.save(contrat);
    }

    private BigDecimal calculerMontant(Reservation reservation) {
        long jours = Math.max(1, ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()));
        return reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));
    }

    private Reservation trouverReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Vehicule trouverVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private void exigerModifiable(Reservation reservation) {
        if (reservation.getStatut() == StatutReservation.ANNULEE
                || reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new IllegalStateException("Reservation annulee ou terminee : modification impossible");
        }
    }

    private void exigerTexte(String valeur, String message) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Les dates de debut et de fin sont obligatoires");
        }
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas etre anterieure a la date de debut");
        }
    }
}
