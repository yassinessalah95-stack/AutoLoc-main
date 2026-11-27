package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IAffectationService;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

/** Expose les services d'affectation : aucune logique metier ici. */
@RestController
@RequestMapping("/api/affectations")
@RequiredArgsConstructor
@Tag(name = "Affectations", description = "Association des entites entre elles")
public class AffectationController {

    private final IAffectationService affectationService;

    @Operation(summary = "Affecter une reservation a un client", description = "Le client est recherche par nom et prenom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reservation affectee",
                    content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Reservation ou client introuvable", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Plusieurs clients homonymes, ou reservation annulee/terminee", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/reservations/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(@PathVariable Long idReservation,
                                                              @RequestParam String nom,
                                                              @RequestParam String prenom) {
        return affectationService.affecterReservationAClient(idReservation, nom, prenom);
    }

    @Operation(summary = "Affecter un equipement a un vehicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Equipement affecte",
                    content = @Content(schema = @Schema(implementation = VehiculeDTO.class))),
            @ApiResponse(responseCode = "404", description = "Vehicule ou equipement introuvable", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Equipement deja affecte a ce vehicule", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return affectationService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter une maintenance a un vehicule",
            description = "Le vehicule est recherche par immatriculation et passe au statut MAINTENANCE.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Maintenance creee",
                    content = @Content(schema = @Schema(implementation = VehiculeDTO.class))),
            @ApiResponse(responseCode = "400", description = "Description ou immatriculation vide", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Vehicule introuvable", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Vehicule actuellement loue", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/vehicules/{immatriculation}/maintenance")
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO affecterMaintenanceAvehicule(@PathVariable String immatriculation,
                                                     @RequestParam String description) {
        return affectationService.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @Operation(summary = "Affecter un contrat a une reservation",
            description = "La reservation est identifiee par ses dates de debut et de fin (sans contrat).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contrat cree",
                    content = @Content(schema = @Schema(implementation = ContratDTO.class))),
            @ApiResponse(responseCode = "400", description = "Dates invalides", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Aucune reservation sans contrat a ces dates", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Plusieurs reservations possibles", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/contrats")
    @ResponseStatus(HttpStatus.CREATED)
    public ContratDTO affecterContratAReservation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return affectationService.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @Operation(summary = "Creer une reservation et son contrat",
            description = "Les deux sont crees dans une seule transaction : si l'un echoue, rien n'est enregistre.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reservation et contrat crees",
                    content = @Content(schema = @Schema(implementation = ReservationResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Donnees invalides", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Client ou vehicule introuvable", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Vehicule en maintenance ou deja reserve", content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping("/reservations-avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @Valid @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return affectationService.creerReservationEtContratAssocie(requestDTO);
    }
}
