# ⚡ Quick Start - Test des Schedulers

## 🚀 En 5 minutes

### Étape 1 : Charger les données de test (MySQL Workbench)
```sql
-- Ouvrir et exécuter ce fichier dans MySQL Workbench :
src/main/resources/data-test-schedulers.sql
```
**Résultat attendu** : Message de succès montrant X contrats et Y réservations créés

---

### Étape 2 : Démarrer l'application
```powershell
cd "c:\Users\boule\Desktop\4eme Cloud\SI\AutoLoc-main\autoloc-api"
.\mvnw.cmd spring-boot:run
```
**Attendre** : `Started AutolocApiApplication` dans la console

---

### Étape 3 : Ouvrir Swagger
**URL** : http://localhost:8081/api/swagger-ui.html

Cherchez la section **"Test Schedulers"** (tout en bas généralement)

---

### Étape 4 : Tester les 3 endpoints

#### 🔵 Test 1 : Vérifier les contrats expirant sous 48h
1. Cliquez sur `POST /api/test-scheduler/contrats`
2. **Try it out** → **Execute**
3. ✅ Vérifiez : `"status": "success"` (code 200)

#### 🔵 Test 2 : Libérer les véhicules
1. Cliquez sur `POST /api/test-scheduler/vehicules`
2. **Try it out** → **Execute**
3. ✅ Vérifiez : `"status": "success"` (code 200)

#### 🔵 Test 3 : Exécuter les deux
1. Cliquez sur `POST /api/test-scheduler/all`
2. **Try it out** → **Execute**
3. ✅ Vérifiez : `"status": "success"` (code 200)

---

### Étape 5 : Vérifier les logs
Dans **IntelliJ Console** ou **Terminal**, cherchez :

```
=== Début de la vérification des contrats expirant sous 48h ===
⚠️ 2 contrat(s) expire(nt) dans les 48 prochaines heures:
  - Contrat ID: 15 | Date fin: 2026-10-18 | Jours restants: 2
...

=== Début de la libération des véhicules ===
Traitement de 2 réservation(s) terminée(s):
  - Réservation ID: 8 | Statut: TERMINEE
    → Véhicule ID: 1 | Statut: LOUE → DISPONIBLE
✅ Résumé: 2 réservation(s) terminée(s), 2 véhicule(s) libéré(s)
```

---

## 📸 Captures à faire

1. **Swagger Response** - Montrer `"status": "success"`
2. **Console Logs** - Montrer les lignes avec ⚠️ et ✅
3. **MySQL Before/After** (optionnel)

---

## 🎯 Qu'est-ce qui se passe ?

| Service | Que fait-il ? | Quand automatiquement ? |
|---------|---------------|------------------------|
| **ContratScheduler** | Alerte sur contrats expirant dans 48h | Lun-Ven à 7h00 |
| **VehiculeScheduler** | Libère véhicules + termine réservations | Tous les jours à 1h00 |

---

## 🔧 Problèmes courants

### "Aucun contrat n'expire dans les 48h"
➜ Réexécutez `data-test-schedulers.sql` dans MySQL Workbench

### "Aucune réservation à terminer"
➜ Vérifiez que le script SQL a bien créé les réservations

### Erreur 500
➜ Vérifiez les logs IntelliJ pour le message d'erreur exact

---

## 📚 Documentation complète

Pour plus de détails, consultez : **GUIDE_TEST_SCHEDULERS.md**

---

## ✅ Checklist rapide

- [ ] Script SQL exécuté (données créées)
- [ ] Application démarrée
- [ ] Swagger ouvert
- [ ] 3 endpoints testés avec succès
- [ ] Logs vérifiés (contrats + véhicules)
- [ ] Captures d'écran prises

---

**🎉 C'est tout ! Les schedulers fonctionnent automatiquement en production.**
