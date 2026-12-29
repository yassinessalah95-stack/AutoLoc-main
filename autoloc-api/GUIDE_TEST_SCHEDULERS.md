# Guide de Test des Services Planifiés

## 🎯 Objectif
Tester les deux services planifiés créés pour AutoLoc :
1. **ContratSchedulerService** - Vérifie les contrats expirant sous 48h
2. **VehiculeSchedulerService** - Libère les véhicules et termine les réservations

---

## 📋 Prérequis

### 1. Données de test nécessaires
Avant de tester, vous devez avoir en base de données :

#### Pour tester ContratSchedulerService :
- ✅ Au moins 1 contrat avec `dateFin` dans les 2 prochains jours
- ✅ Au moins 1 réservation associée au contrat

#### Pour tester VehiculeSchedulerService :
- ✅ Au moins 1 réservation avec statut `EN_COURS`
- ✅ Date de fin de la réservation **avant aujourd'hui** (date passée)
- ✅ Un véhicule associé à cette réservation

---

## 🔧 Étape 1 : Créer les données de test

### Option A : Via SQL (MySQL Workbench)

```sql
-- 1. Créer un client pour les tests
INSERT INTO client (nom, prenom, num_permis, email, adresse, code_postal, telephone)
VALUES ('Dupont', 'Jean', 'PERMIS123456', 'jean.dupont@test.com', '123 Rue Test', '1000', '12345678');

SET @clientId = LAST_INSERT_ID();

-- 2. Vérifier qu'on a un véhicule disponible
SELECT id, immatriculation, statut FROM vehicule LIMIT 1;

-- Supposons que le véhicule a l'ID 1
SET @vehiculeId = 1;

-- 3. Créer une réservation TERMINÉE (date passée)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id, vehicule_id)
VALUES (
    DATE_SUB(CURDATE(), INTERVAL 5 DAY),  -- Il y a 5 jours
    DATE_SUB(CURDATE(), INTERVAL 1 DAY),  -- Hier
    'Tunis Centre',
    'Tunis Centre',
    'EN_COURS',  -- On le laisse EN_COURS pour que le scheduler le termine
    @clientId,
    @vehiculeId
);

SET @reservationId = LAST_INSERT_ID();

-- 4. Mettre le véhicule en statut LOUE
UPDATE vehicule SET statut = 'LOUE' WHERE id = @vehiculeId;

-- 5. Créer un contrat expirant dans 2 jours
INSERT INTO contrat (numero_contrat, date_signature, date_debut, date_fin, montant_total, conditions, reservation_id)
VALUES (
    CONCAT('CONT-', UNIX_TIMESTAMP()),
    CURDATE(),
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 2 DAY),  -- Dans 2 jours
    500.00,
    'Test contrat expiration',
    @reservationId
);

-- 6. Vérifier les données créées
SELECT 
    r.id AS reservation_id,
    r.date_fin AS reservation_date_fin,
    r.statut AS reservation_statut,
    v.immatriculation,
    v.statut AS vehicule_statut,
    c.id AS contrat_id,
    c.date_fin AS contrat_date_fin
FROM reservation r
LEFT JOIN vehicule v ON r.vehicule_id = v.id
LEFT JOIN contrat c ON c.reservation_id = r.id
WHERE r.id = @reservationId;
```

### Option B : Via Swagger UI

1. Créer un client avec `POST /api/clients`
2. Créer une réservation avec `POST /api/reservations` (mettez une date de fin **hier**)
3. Créer un contrat avec `POST /api/contrats` (mettez une date de fin **dans 2 jours**)

---

## 🧪 Étape 2 : Tester via Swagger

### 1. Démarrer l'application

```powershell
cd "c:\Users\boule\Desktop\4eme Cloud\SI\AutoLoc-main\autoloc-api"
.\mvnw.cmd spring-boot:run
```

### 2. Ouvrir Swagger UI

Ouvrez votre navigateur : **http://localhost:8081/api/swagger-ui.html**

### 3. Trouver la section "Test Schedulers"

Dans Swagger, cherchez le groupe **"Test Schedulers"**. Vous verrez 3 endpoints :

#### 📌 Endpoint 1 : `POST /api/test-scheduler/contrats`
**Teste la vérification des contrats expirant sous 48h**

**Étapes :**
1. Cliquez sur l'endpoint
2. Cliquez sur **"Try it out"**
3. Cliquez sur **"Execute"**

**Réponse attendue :**
```json
{
  "status": "success",
  "message": "Vérification des contrats exécutée avec succès",
  "info": "Consultez les logs de l'application pour voir les contrats expirant sous 48h",
  "service": "ContratSchedulerService",
  "execution": "Normalement planifié : Lun-Ven à 7h00 (cron: 0 0 7 * * MON-FRI)"
}
```

**Dans les logs (console IntelliJ) :**
```
=== Début de la vérification des contrats expirant sous 48h ===
⚠️ 1 contrat(s) expire(nt) dans les 48 prochaines heures:
  - Contrat ID: 15 | Date fin: 2026-10-18 | Jours restants: 2 | Réservation ID: 8
=== Fin de la vérification des contrats ===
```

---

#### 📌 Endpoint 2 : `POST /api/test-scheduler/vehicules`
**Teste la libération des véhicules et la clôture des réservations**

**Étapes :**
1. Cliquez sur l'endpoint
2. Cliquez sur **"Try it out"**
3. Cliquez sur **"Execute"**

**Réponse attendue :**
```json
{
  "status": "success",
  "message": "Libération des véhicules et clôture des réservations exécutée avec succès",
  "info": "Consultez les logs pour voir le nombre de véhicules libérés et réservations terminées",
  "service": "VehiculeSchedulerService",
  "execution": "Normalement planifié : Tous les jours à 1h00 (cron: 0 0 1 * * *)"
}
```

**Dans les logs (console IntelliJ) :**
```
=== Début de la libération des véhicules et clôture des réservations ===
Traitement de 1 réservation(s) terminée(s):
  - Réservation ID: 8 | Date fin: 2026-10-15 | Statut: TERMINEE
    → Véhicule ID: 1 | Immatriculation: 123TUN456 | Statut: LOUE → DISPONIBLE
✅ Résumé: 1 réservation(s) terminée(s), 1 véhicule(s) libéré(s)
=== Fin de la libération des véhicules et clôture des réservations ===
```

---

#### 📌 Endpoint 3 : `POST /api/test-scheduler/all`
**Exécute les deux services en séquence**

**Étapes :**
1. Cliquez sur l'endpoint
2. Cliquez sur **"Try it out"**
3. Cliquez sur **"Execute"**

**Réponse attendue :**
```json
{
  "contrats": "Vérification des contrats exécutée",
  "vehicules": "Libération des véhicules exécutée",
  "status": "success",
  "message": "Les deux services ont été exécutés avec succès",
  "info": "Consultez les logs de l'application pour voir les résultats détaillés"
}
```

---

## 📊 Étape 3 : Vérifier les résultats

### 1. Vérifier dans les logs (Console IntelliJ)

Cherchez les lignes commençant par :
- `=== Début de la vérification des contrats ===`
- `=== Début de la libération des véhicules ===`

### 2. Vérifier en base de données (MySQL Workbench)

```sql
-- Vérifier que la réservation est passée à TERMINEE
SELECT id, date_fin, statut 
FROM reservation 
WHERE statut = 'TERMINEE';

-- Vérifier que le véhicule est DISPONIBLE
SELECT id, immatriculation, statut 
FROM vehicule 
WHERE statut = 'DISPONIBLE';

-- Vérifier les contrats expirant bientôt
SELECT id, numero_contrat, date_fin, 
       DATEDIFF(date_fin, CURDATE()) AS jours_restants
FROM contrat
WHERE date_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 2 DAY);
```

### 3. Vérifier via Swagger (Alternative)

**Après avoir exécuté le test VehiculeScheduler :**

1. `GET /api/reservations/{id}` → Vérifier que `statut` = `TERMINEE`
2. `GET /api/vehicules/{id}` → Vérifier que `statut` = `DISPONIBLE`

---

## 🎬 Captures d'écran attendues

### Capture 1 : Swagger - Section Test Schedulers
Vous devriez voir les 3 endpoints dans Swagger UI :
```
▼ Test Schedulers
  POST /api/test-scheduler/contrats
  POST /api/test-scheduler/vehicules
  POST /api/test-scheduler/all
```

### Capture 2 : Réponse Swagger réussie
```json
{
  "status": "success",
  "message": "...",
  ...
}
```
**Code HTTP : 200 OK**

### Capture 3 : Logs dans la console IntelliJ
```
INFO  t.e.a.a.s.ContratSchedulerService : === Début de la vérification ===
WARN  t.e.a.a.s.ContratSchedulerService : ⚠️ 1 contrat(s) expire(nt)...
INFO  t.e.a.a.s.VehiculeSchedulerService : === Début de la libération ===
INFO  t.e.a.a.s.VehiculeSchedulerService : ✅ Résumé: 1 réservation(s) terminée(s)
```

### Capture 4 : Vérification SQL (MySQL Workbench)
Résultat de la requête montrant :
- Réservation avec `statut = 'TERMINEE'`
- Véhicule avec `statut = 'DISPONIBLE'`

---

## 🐛 Dépannage

### Problème 1 : "Aucune réservation à terminer"
**Cause** : Pas de réservation avec date de fin passée et statut EN_COURS

**Solution** :
```sql
-- Créer une réservation avec date passée
UPDATE reservation 
SET date_fin = DATE_SUB(CURDATE(), INTERVAL 1 DAY),
    statut = 'EN_COURS'
WHERE id = <votre_reservation_id>;
```

### Problème 2 : "Aucun contrat n'expire dans les 48h"
**Cause** : Pas de contrat avec date de fin dans les 2 prochains jours

**Solution** :
```sql
-- Modifier la date de fin d'un contrat existant
UPDATE contrat 
SET date_fin = DATE_ADD(CURDATE(), INTERVAL 1 DAY)
WHERE id = <votre_contrat_id>;
```

### Problème 3 : Erreur 500 Internal Server Error
**Cause** : Problème de configuration ou données manquantes

**Solution** :
1. Vérifier les logs de l'application
2. Vérifier que les IDs existent en base
3. Vérifier les relations entre entités

---

## 📅 Planification automatique

Ces services s'exécutent automatiquement :

| Service | Fréquence | Heure | Cron Expression |
|---------|-----------|-------|-----------------|
| **ContratScheduler** | Lun-Ven | 7h00 | `0 0 7 * * MON-FRI` |
| **VehiculeScheduler** | Tous les jours | 1h00 | `0 0 1 * * *` |

**En production :**
- Ces services tourneront automatiquement en arrière-plan
- Les logs seront enregistrés dans les fichiers de log
- Aucune action manuelle nécessaire

---

## ✅ Checklist de validation

Cochez après chaque test réussi :

- [ ] Données de test créées en base de données
- [ ] Application démarrée avec succès
- [ ] Swagger UI accessible sur http://localhost:8081/api/swagger-ui.html
- [ ] Endpoint `/api/test-scheduler/contrats` testé avec succès (200 OK)
- [ ] Logs montrent les contrats expirant sous 48h
- [ ] Endpoint `/api/test-scheduler/vehicules` testé avec succès (200 OK)
- [ ] Logs montrent les véhicules libérés et réservations terminées
- [ ] Vérification SQL : réservation passée à TERMINEE
- [ ] Vérification SQL : véhicule passé à DISPONIBLE
- [ ] Endpoint `/api/test-scheduler/all` testé avec succès (200 OK)
- [ ] Captures d'écran prises pour documentation

---

## 📸 Que capturer ?

Pour votre documentation ou rapport, prenez ces captures :

1. **Swagger UI** - Liste des 3 endpoints dans "Test Schedulers"
2. **Swagger Response** - Réponse JSON avec `"status": "success"`
3. **Console Logs** - Logs montrant l'exécution des services
4. **MySQL Workbench** - Résultat des requêtes de vérification
5. **Données avant/après** - Comparaison du statut des réservations/véhicules

---

## 🎓 Conclusion

Avec ce guide, vous pouvez :
✅ Tester immédiatement les services sans attendre 1h ou 7h  
✅ Vérifier que la logique métier fonctionne correctement  
✅ Capturer les résultats pour votre documentation  
✅ Comprendre le comportement attendu en production

**Prochaine étape** : Laisser l'application tourner et observer les exécutions automatiques !
