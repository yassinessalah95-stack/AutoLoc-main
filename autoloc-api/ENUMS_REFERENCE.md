# Référence des Enums - AutoLoc

## 📋 Liste des Enums disponibles

### 1. StatutReservation
**Fichier**: `domain/StatutReservation.java`

**Valeurs**:
- `EN_ATTENTE` - Réservation en attente de confirmation
- `CONFIRMEE` - Réservation confirmée (utilisée par les schedulers)
- `ANNULEE` - Réservation annulée
- `TERMINEE` - Réservation terminée (fin de location)

**Utilisé dans**:
- `VehiculeSchedulerService` - Cherche les réservations `CONFIRMEE` avec date passée
- `Reservation` entity - Champ `statut`

**⚠️ Important**: Il n'y a pas de statut `EN_COURS` ! Utilisez `CONFIRMEE` pour les réservations actives.

---

### 2. StatutVehicule
**Fichier**: `domain/StatutVehicule.java`

**Valeurs**:
- `DISPONIBLE` - Véhicule disponible pour location
- `LOUE` - Véhicule actuellement loué
- `EN_MAINTENANCE` - Véhicule en maintenance
- `HORS_SERVICE` - Véhicule hors service

**Utilisé dans**:
- `VehiculeSchedulerService` - Change le statut à `DISPONIBLE` après fin de location
- `Vehicule` entity - Champ `statut`

---

### 3. CategorieVehicule
**Fichier**: `domain/CategorieVehicule.java`

**Valeurs**:
- `ECONOMIQUE` - Voitures économiques
- `CONFORT` - Voitures confortables
- `LUXE` - Voitures de luxe
- `UTILITAIRE` - Véhicules utilitaires
- `SUV` - SUV et 4x4

**Utilisé dans**:
- `Vehicule` entity - Champ `categorie`

---

### 4. ModePaiement
**Fichier**: `domain/ModePaiement.java`

**Valeurs**:
- `ESPECES` - Paiement en espèces
- `CARTE_BANCAIRE` - Carte bancaire
- `CHEQUE` - Chèque
- `VIREMENT` - Virement bancaire

**Utilisé dans**:
- `Paiement` entity - Champ `modePaiement`

---

### 5. RoleEmploye
**Fichier**: `domain/RoleEmploye.java`

**Valeurs**:
- `GERANT` - Gérant d'agence
- `AGENT` - Agent de location
- `TECHNICIEN` - Technicien maintenance

**Utilisé dans**:
- `Employe` entity - Champ `role`

---

## 🔄 Transitions de statut pour les Schedulers

### VehiculeSchedulerService (1h00 tous les jours)

**Logique**:
1. Trouve réservations avec:
   - `statut = CONFIRMEE`
   - `dateFin < aujourd'hui`
2. Change statut:
   - Réservation: `CONFIRMEE` → `TERMINEE`
   - Véhicule: `LOUE` → `DISPONIBLE`

**Flux complet**:
```
Réservation créée → EN_ATTENTE
↓ (validation manuelle)
CONFIRMEE (réservation active)
↓ (scheduler automatique quand dateFin < today)
TERMINEE (fin de location)
```

### ContratSchedulerService (7h00 Lun-Ven)

**Logique**:
1. Trouve contrats dont:
   - `reservation.dateFin` entre aujourd'hui et +2 jours
2. Affiche alerte dans les logs (pas de modification)

---

## 🧪 Tests avec Swagger

### Créer une réservation confirmée
```json
{
  "dateDebut": "2026-10-10",
  "dateFin": "2026-10-15",
  "lieuDepart": "Tunis",
  "lieuRetour": "Tunis",
  "statut": "CONFIRMEE",
  "clientId": 1,
  "vehiculeId": 1
}
```

### Changer statut véhicule
```json
{
  "statut": "LOUE"  // ou DISPONIBLE, EN_MAINTENANCE, HORS_SERVICE
}
```

---

## ❌ Erreurs courantes

### Erreur: "cannot find symbol EN_COURS"
**Cause**: Le statut `EN_COURS` n'existe pas dans l'enum `StatutReservation`

**Solution**: Utilisez `CONFIRMEE` à la place
```java
// ❌ Incorrect
if (reservation.getStatut() == StatutReservation.EN_COURS)

// ✅ Correct
if (reservation.getStatut() == StatutReservation.CONFIRMEE)
```

### Erreur: Valeur SQL invalide
**Cause**: Insertion d'une valeur qui n'existe pas dans l'enum

**Solution**: Vérifiez que la valeur SQL correspond exactement à l'enum
```sql
-- ❌ Incorrect
INSERT INTO reservation (..., statut) VALUES (..., 'EN_COURS');

-- ✅ Correct
INSERT INTO reservation (..., statut) VALUES (..., 'CONFIRMEE');
```

---

## 📚 Références

Pour voir la définition complète de chaque enum :
```
src/main/java/tn/esprit/autoloc/autolocapi/domain/
├── StatutReservation.java
├── StatutVehicule.java
├── CategorieVehicule.java
├── ModePaiement.java
└── RoleEmploye.java
```

---

## ✅ Checklist de validation

Avant de créer des données de test ou d'écrire du code :

- [ ] Vérifier que les valeurs d'enum utilisées existent réellement
- [ ] Utiliser `CONFIRMEE` pour les réservations actives, pas `EN_COURS`
- [ ] Respecter la casse exacte (majuscules avec underscores)
- [ ] Tester dans Swagger avec les valeurs correctes
- [ ] Vérifier les logs pour détecter les erreurs de validation

---

**Dernière mise à jour**: 2026-10-16
