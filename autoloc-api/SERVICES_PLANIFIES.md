# Services Planifiés (Scheduled Tasks) - AutoLoc

## Vue d'ensemble

Deux services planifiés ont été implémentés pour automatiser la gestion des contrats et des véhicules :

1. **ContratSchedulerService** - Vérification des contrats expirant sous 48h
2. **VehiculeSchedulerService** - Libération automatique des véhicules et clôture des réservations

---

## 1. ContratSchedulerService

### Description
Service qui identifie les contrats arrivant à échéance dans les prochaines 48 heures.

### Planification
- **Fréquence** : Tous les jours de la semaine (Lundi à Vendredi)
- **Heure d'exécution** : 7h00 du matin
- **Cron Expression** : `0 0 7 * * MON-FRI`

### Fonctionnalités
✅ Récupère tous les contrats actifs  
✅ Filtre ceux dont la date de fin est dans les 48 prochaines heures  
✅ Affiche un rapport détaillé dans les logs :
   - Nombre de contrats concernés
   - ID du contrat
   - Date de fin
   - Nombre de jours restants
   - ID de la réservation associée

### Exemple de logs
```
=== Début de la vérification des contrats expirant sous 48h ===
⚠️ 2 contrat(s) expire(nt) dans les 48 prochaines heures:
  - Contrat ID: 15 | Date fin: 2026-10-18 | Jours restants: 2 | Réservation ID: 8
  - Contrat ID: 22 | Date fin: 2026-10-17 | Jours restants: 1 | Réservation ID: 12
=== Fin de la vérification des contrats ===
```

### Cas d'usage
- **Alerte préventive** : Permet d'anticiper les fins de contrat
- **Gestion proactive** : Facilite la planification du renouvellement ou du retour du véhicule
- **Suivi client** : Possibilité d'envoyer des notifications aux clients (future évolution)

---

## 2. VehiculeSchedulerService

### Description
Service qui automatise la libération des véhicules et la clôture des réservations terminées.

### Planification
- **Fréquence** : Tous les jours (7 jours sur 7)
- **Heure d'exécution** : 1h00 du matin
- **Cron Expression** : `0 0 1 * * *`

### Fonctionnalités
✅ Identifie les réservations avec statut `CONFIRMEE` dont la date de fin est passée  
✅ Change le statut de la réservation à `TERMINEE`  
✅ Libère le véhicule associé en changeant son statut à `DISPONIBLE`  
✅ Enregistre les modifications en base de données  
✅ Génère un rapport détaillé dans les logs

### Exemple de logs
```
=== Début de la libération des véhicules et clôture des réservations ===
Traitement de 3 réservation(s) terminée(s):
  - Réservation ID: 5 | Date fin: 2026-10-15 | Statut: TERMINEE
    → Véhicule ID: 2 | Immatriculation: 123TUN456 | Statut: LOUE → DISPONIBLE
  - Réservation ID: 8 | Date fin: 2026-10-14 | Statut: TERMINEE
    → Véhicule ID: 4 | Immatriculation: 789TUN012 | Statut: LOUE → DISPONIBLE
✅ Résumé: 3 réservation(s) terminée(s), 3 véhicule(s) libéré(s)
=== Fin de la libération des véhicules et clôture des réservations ===
```

### Logique métier
1. **Filtrage** : Ne traite que les réservations avec statut `CONFIRMEE` et date de fin < date actuelle
2. **Transaction** : Utilise `@Transactional` pour garantir la cohérence des données
3. **Mise à jour** :
   - Réservation : `CONFIRMEE` → `TERMINEE`
   - Véhicule : `LOUE` → `DISPONIBLE`

### Cas d'usage
- **Automatisation** : Libère automatiquement les véhicules sans intervention manuelle
- **Disponibilité** : Rend les véhicules disponibles pour de nouvelles réservations
- **Cohérence** : Garantit que les statuts reflètent la réalité

---

## Configuration technique

### Activation
L'annotation `@EnableScheduling` a été ajoutée dans `AutolocApiApplication.java` :

```java
@SpringBootApplication
@EnableScheduling
public class AutolocApiApplication {
    // ...
}
```

### Expressions Cron

#### Format général
```
Seconde Minute Heure Jour_Mois Mois Jour_Semaine
```

#### ContratSchedulerService : `0 0 7 * * MON-FRI`
- `0` : Seconde 0
- `0` : Minute 0
- `7` : 7h du matin
- `*` : Tous les jours du mois
- `*` : Tous les mois
- `MON-FRI` : Lundi à Vendredi

#### VehiculeSchedulerService : `0 0 1 * * *`
- `0` : Seconde 0
- `0` : Minute 0
- `1` : 1h du matin
- `*` : Tous les jours du mois
- `*` : Tous les mois
- `*` : Tous les jours de la semaine

---

## Logs et Monitoring

### Framework de logging
Les deux services utilisent **Slf4j** avec **Lombok** :
```java
@Slf4j
public class ContratSchedulerService {
    // log.info(), log.warn(), log.error() disponibles
}
```

### Niveaux de logs
- `INFO` : Début/Fin d'exécution, résumés
- `WARN` : Alertes (contrats expirant sous 48h)
- `DEBUG` : Détails techniques (si activé)

### Activation des logs détaillés (application.properties)
```properties
# Logs des schedulers
logging.level.tn.esprit.autoloc.autolocapi.scheduler=DEBUG

# Logs SQL pour voir les requêtes
logging.level.org.hibernate.SQL=DEBUG
```

---

## Test manuel

### Option 1 : Modifier temporairement la cron expression
Pour tester immédiatement sans attendre 1h ou 7h, modifier temporairement :

```java
// Test toutes les 30 secondes
@Scheduled(cron = "*/30 * * * * *")
```

### Option 2 : Utiliser fixedDelay (en millisecondes)
```java
// Test toutes les 10 secondes
@Scheduled(fixedDelay = 10000)
```

### Option 3 : Créer un endpoint de test
Ajouter un contrôleur pour déclencher manuellement :

```java
@RestController
@RequestMapping("/test-scheduler") // /api est ajouté par server.servlet.context-path
public class SchedulerTestController {
    
    @Autowired
    private ContratSchedulerService contratScheduler;
    
    @Autowired
    private VehiculeSchedulerService vehiculeScheduler;
    
    @PostMapping("/contrats")
    public String testContrats() {
        contratScheduler.verifierContratsExpireSous48h();
        return "Vérification des contrats exécutée";
    }
    
    @PostMapping("/vehicules")
    public String testVehicules() {
        vehiculeScheduler.libererVehiculesEtTerminerReservations();
        return "Libération des véhicules exécutée";
    }
}
```

---

## Améliorations futures

### ContratSchedulerService
- [ ] Envoyer des emails aux clients
- [ ] Envoyer des SMS de rappel
- [ ] Créer des notifications dans l'application
- [ ] Générer un rapport Excel quotidien

### VehiculeSchedulerService
- [ ] Vérifier l'état du véhicule avant libération
- [ ] Créer une tâche de nettoyage automatique
- [ ] Notifier l'agence de la disponibilité
- [ ] Calculer et enregistrer les statistiques d'utilisation

### Autres services planifiés possibles
- [ ] Service de sauvegarde automatique (backup database)
- [ ] Service de nettoyage des logs anciens
- [ ] Service de calcul des revenus mensuels
- [ ] Service de génération de rapports statistiques

---

## Dépendances

Aucune dépendance supplémentaire nécessaire. Spring Boot inclut déjà :
- `spring-context` (pour `@Scheduled`)
- `spring-tx` (pour `@Transactional`)

---

## Conclusion

Ces deux services planifiés automatisent des tâches critiques de gestion :
- **Anticipation** des fins de contrat (ContratSchedulerService)
- **Libération automatique** des véhicules (VehiculeSchedulerService)

Ils s'exécutent en arrière-plan sans intervention humaine, améliorant ainsi l'efficacité opérationnelle du système AutoLoc.
