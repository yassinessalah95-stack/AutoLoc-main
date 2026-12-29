package tn.esprit.autoloc.autolocapi.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.autolocapi.domain.*;
import tn.esprit.autoloc.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autoloc.autolocapi.repository.*;
import tn.esprit.autoloc.autolocapi.web.dto.*;
import tn.esprit.autoloc.autolocapi.web.mapper.*;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AffectationServiceImpl implements IAffectationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    private final VehiculeMapper vehiculeMapper;
    private final ContratMapper contratMapper;

    // ── Service 1 : Affecter une réservation à un client ──────────────────────
    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        // Récupérer la réservation
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));

        // Chercher le client par nom et prénom
        Client client = clientRepository.findByNomAndPrenom(nom, prenom)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Client avec nom '" + nom + "' et prénom '" + prenom + "' introuvable"));

        // Affecter le client à la réservation
        reservation.setClient(client);
        Reservation saved = reservationRepository.save(reservation);

        // Construire le DTO de réponse
        return buildReservationResponseDTO(saved);
    }

    // ── Service 2 : Affecter un véhicule à un équipement ──────────────────────
    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        // Récupérer le véhicule
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));

        // Récupérer l'équipement
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));

        // Ajouter l'équipement au véhicule (si pas déjà présent)
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new java.util.ArrayList<>());
        }
        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
        }

        Vehicule saved = vehiculeRepository.save(vehicule);
        return vehiculeMapper.toDTO(saved);
    }

    // ── Service 3 : Affecter une maintenance à un véhicule ────────────────────
    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        // Récupérer le véhicule par immatriculation
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Véhicule avec immatriculation '" + immatriculation + "' introuvable"));

        // Créer la maintenance
        Maintenance maintenance = new Maintenance();
        maintenance.setDescription(description);
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setVehicule(vehicule);

        maintenanceRepository.save(maintenance);

        return vehiculeMapper.toDTO(vehicule);
    }

    // ── Service 4 : Affecter un contrat à une réservation ─────────────────────
    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        // Chercher une réservation par dates
        Reservation reservation = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucune réservation trouvée entre " + dateDebut + " et " + dateFin));

        // Créer le contrat
        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(java.math.BigDecimal.ZERO); // À calculer selon votre logique
        contrat.setValide(true);
        contrat.setReservation(reservation);

        Contrat saved = contratRepository.save(contrat);
        return contratMapper.toDTO(saved);
    }

    // ── Service 5 : Créer réservation + contrat associé ───────────────────────
    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        // Récupérer le véhicule et le client
        Vehicule vehicule = vehiculeRepository.findById(requestDTO.getVehiculeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", requestDTO.getVehiculeId()));

        Client client = clientRepository.findById(requestDTO.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", requestDTO.getClientId()));

        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.getDateDebut());
        reservation.setDateFin(requestDTO.getDateFin());
        reservation.setStatut(requestDTO.getStatut());
        reservation.setVehicule(vehicule);
        reservation.setClient(client);

        Reservation savedReservation = reservationRepository.save(reservation);

        // Créer le contrat associé
        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.getDateSignature());
        contrat.setMontantTotal(requestDTO.getMontantTotal());
        contrat.setValide(requestDTO.isValide());
        contrat.setReservation(savedReservation);

        Contrat savedContrat = contratRepository.save(contrat);

        // Construire la réponse
        return buildReservationResponseDTO(savedReservation, savedContrat.getIdContrat());
    }

    // ── Méthodes utilitaires ──────────────────────────────────────────────────
    private ReservationResponseDTO buildReservationResponseDTO(Reservation reservation) {
        return buildReservationResponseDTO(reservation, null);
    }

    private ReservationResponseDTO buildReservationResponseDTO(Reservation reservation, Long contratId) {
        return ReservationResponseDTO.builder()
                .idReservation(reservation.getIdReservation())
                .dateDebut(reservation.getDateDebut())
                .dateFin(reservation.getDateFin())
                .statut(reservation.getStatut())
                .vehiculeId(reservation.getVehicule() != null ? reservation.getVehicule().getIdVehicule() : null)
                .vehiculeImmatriculation(reservation.getVehicule() != null ? reservation.getVehicule().getImmatriculation() : null)
                .clientId(reservation.getClient() != null ? reservation.getClient().getIdClient() : null)
                .clientNom(reservation.getClient() != null ? reservation.getClient().getNom() : null)
                .clientPrenom(reservation.getClient() != null ? reservation.getClient().getPrenom() : null)
                .contratId(contratId)
                .build();
    }
}
