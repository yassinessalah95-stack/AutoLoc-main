package tn.esprit.autoloc.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Creation d'une reservation et de son contrat en une seule operation")
public record ReservationWithContratRequestDTO(
        @NotNull(message = "La date de debut est obligatoire") @Schema(example = "2027-06-01") LocalDate dateDebut,
        @NotNull(message = "La date de fin est obligatoire") @Schema(example = "2027-06-05") LocalDate dateFin,
        @NotNull(message = "Le client est obligatoire") @Schema(example = "1") Long clientId,
        @NotNull(message = "Le vehicule est obligatoire") @Schema(example = "1") Long vehiculeId,
        @NotNull(message = "La date de signature est obligatoire") @Schema(example = "2027-05-20") LocalDate dateSignature,
        @Digits(integer = 8, fraction = 2, message = "Montant total : 8 chiffres entiers et 2 decimales au maximum")
        @PositiveOrZero(message = "Le montant total ne peut pas etre negatif")
        @Schema(description = "Facultatif : calcule (tarif journalier x jours) si absent", example = "340.00")
        BigDecimal montantTotal) {
}
