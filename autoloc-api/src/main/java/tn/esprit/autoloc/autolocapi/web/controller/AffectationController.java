package tn.esprit.autoloc.autolocapi.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.service.IAffectationService;
import tn.esprit.autoloc.autolocapi.web.dto.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
@Tag(name = "Affectations", description = "Services d'affectation et de création complexes")
public class AffectationController {

    private final IAffectationService affectationService;

    // ── 1. Affecter une réservation à un client ───────────────────────────────
    @Operation(summary = "Affecter une réservation à un client par nom et prénom")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Affectation réussie"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable")
    })
    @PutMapping("/reservations/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(
            @Parameter(description = "Identifiant de la réservation") @PathVariable Long idReservation,
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    // ── 2. Affecter un véhicule à un équipement ───────────────────────────────
    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Affectation réussie"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    })
    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    // ── 3. Affecter une maintenance à un véhicule ─────────────────────────────
    @Operation(summary = "Créer et affecter une maintenance à un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance créée et affectée"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @PostMapping("/maintenances")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @Parameter(description = "Description de la maintenance") @RequestParam String description,
            @Parameter(description = "Immatriculation du véhicule") @RequestParam String immatriculation) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    // ── 4. Affecter un contrat à une réservation ──────────────────────────────
    @Operation(summary = "Créer et affecter un contrat à une réservation existante")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat créé et affecté"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @PostMapping("/contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @Parameter(description = "Date de signature du contrat") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @Parameter(description = "Date de début de la réservation") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @Parameter(description = "Date de fin de la réservation") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    // ── 5. Créer réservation + contrat associé ────────────────────────────────
    @Operation(summary = "Créer une réservation et son contrat associé en une seule transaction")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")
    })
    @PostMapping("/reservations-avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Parameter(description = "Données de la réservation et du contrat")
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}
