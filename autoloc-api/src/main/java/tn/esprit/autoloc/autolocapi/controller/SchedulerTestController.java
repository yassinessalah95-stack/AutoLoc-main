package tn.esprit.autoloc.autolocapi.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.autolocapi.scheduler.ContratSchedulerService;
import tn.esprit.autoloc.autolocapi.scheduler.VehiculeSchedulerService;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour tester manuellement les services planifiés.
 * Permet de déclencher les tâches sans attendre leur heure d'exécution.
 */
@RestController
@RequestMapping("/test-scheduler") // le préfixe /api vient de server.servlet.context-path
@RequiredArgsConstructor
@Tag(name = "Test Schedulers", description = "Endpoints pour tester manuellement les services planifiés")
public class SchedulerTestController {

    private final ContratSchedulerService contratSchedulerService;
    private final VehiculeSchedulerService vehiculeSchedulerService;

    /**
     * Déclenche manuellement la vérification des contrats expirant sous 48h.
     * Normalement exécuté automatiquement tous les jours à 7h (Lun-Ven).
     */
    @PostMapping("/contrats")
    @Operation(
        summary = "Tester la vérification des contrats",
        description = "Déclenche manuellement le service qui identifie les contrats expirant dans les 48 prochaines heures. " +
                      "Ce service s'exécute normalement tous les jours de la semaine à 7h00."
    )
    public ResponseEntity<Map<String, String>> testVerificationContrats() {
        Map<String, String> response = new HashMap<>();
        
        try {
            contratSchedulerService.verifierContratsExpireSous48h();
            
            response.put("status", "success");
            response.put("message", "Vérification des contrats exécutée avec succès");
            response.put("info", "Consultez les logs de l'application pour voir les contrats expirant sous 48h");
            response.put("service", "ContratSchedulerService");
            response.put("execution", "Normalement planifié : Lun-Ven à 7h00 (cron: 0 0 7 * * MON-FRI)");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la vérification des contrats");
            response.put("error", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Déclenche manuellement la libération des véhicules et la clôture des réservations.
     * Normalement exécuté automatiquement tous les jours à 1h.
     */
    @PostMapping("/vehicules")
    @Operation(
        summary = "Tester la libération des véhicules",
        description = "Déclenche manuellement le service qui libère les véhicules (statut DISPONIBLE) " +
                      "et termine les réservations (statut TERMINEE) dont la date de fin est passée. " +
                      "Ce service s'exécute normalement tous les jours à 1h00."
    )
    public ResponseEntity<Map<String, String>> testLiberationVehicules() {
        Map<String, String> response = new HashMap<>();
        
        try {
            vehiculeSchedulerService.libererVehiculesEtTerminerReservations();
            
            response.put("status", "success");
            response.put("message", "Libération des véhicules et clôture des réservations exécutée avec succès");
            response.put("info", "Consultez les logs pour voir le nombre de véhicules libérés et réservations terminées");
            response.put("service", "VehiculeSchedulerService");
            response.put("execution", "Normalement planifié : Tous les jours à 1h00 (cron: 0 0 1 * * *)");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de la libération des véhicules");
            response.put("error", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Exécute les deux services en séquence.
     */
    @PostMapping("/all")
    @Operation(
        summary = "Tester tous les schedulers",
        description = "Exécute les deux services planifiés en séquence : " +
                      "1. Vérification des contrats expirant sous 48h, " +
                      "2. Libération des véhicules et clôture des réservations."
    )
    public ResponseEntity<Map<String, Object>> testAllSchedulers() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Exécuter le service des contrats
            contratSchedulerService.verifierContratsExpireSous48h();
            response.put("contrats", "Vérification des contrats exécutée");
            
            // Exécuter le service des véhicules
            vehiculeSchedulerService.libererVehiculesEtTerminerReservations();
            response.put("vehicules", "Libération des véhicules exécutée");
            
            response.put("status", "success");
            response.put("message", "Les deux services ont été exécutés avec succès");
            response.put("info", "Consultez les logs de l'application pour voir les résultats détaillés");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Erreur lors de l'exécution des services");
            response.put("error", e.getMessage());
            
            return ResponseEntity.internalServerError().body(response);
        }
    }
}
