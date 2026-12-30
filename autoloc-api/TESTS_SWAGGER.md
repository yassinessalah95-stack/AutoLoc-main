# 🧪 Guide de Test des Services d'Affectation avec Swagger

## 📥 Préparation : Insérer les données de test

1. Ouvrir **MySQL Workbench**
2. Exécuter le fichier `src/main/resources/data-test.sql`
3. Vérifier que les données sont insérées (vous devriez voir des véhicules, clients, etc.)

---

## 🌐 Accéder à Swagger UI

Lancer l'application et ouvrir :
```
http://localhost:8081/api/swagger-ui.html
```

Aller dans la section **"Affectations"**

---

## ✅ Tests à effectuer dans l'ordre

### **Test 1 : Affecter une réservation à un client**

**Endpoint :** `PUT /api/affectations/reservations/{idReservation}/client`

**Paramètres :**
- `idReservation` : `1`
- `nom` : `fedi`
- `prenom` : `boulehmi`

**Résultat attendu :** 200 OK
```json
{
  "idReservation": 1,
  "dateDebut": "2026-11-15",
  "dateFin": "2026-11-20",
  "statut": "EN_ATTENTE",
  "vehiculeId": 1,
  "vehiculeImmatriculation": "TN123",
  "clientId": 2,
  "clientNom": "fedi",
  "clientPrenom": "boulehmi",
  "contratId": null
}
```

---

### **Test 2 : Affecter un équipement à un véhicule**

**Endpoint :** `PUT /api/affectations/vehicules/{idVehicule}/equipements/{idEquipement}`

**Paramètres :**
- `idVehicule` : `1`
- `idEquipement` : `3` (Siège bébé - pas encore affecté au véhicule 1)

**Résultat attendu :** 200 OK
```json
{
  "idVehicule": 1,
  "immatriculation": "TN123",
  "marque": "Renault",
  "modele": "Clio",
  "equipementIds": [1, 2, 3]  // GPS, Clim, Siège bébé
}
```

---

### **Test 3 : Créer une maintenance pour un véhicule**

**Endpoint :** `POST /api/affectations/maintenances`

**Paramètres :**
- `description` : `Vidange`
- `immatriculation` : `TN123`

**Résultat attendu :** 200 OK
```json
{
  "idVehicule": 1,
  "immatriculation": "TN123",
  "marque": "Renault",
  "modele": "Clio",
  ...
}
```

✅ Une maintenance est créée et liée au véhicule TN123, qui passe au statut `MAINTENANCE`

---

### **Test 4 : Créer un contrat pour une réservation existante**

**Endpoint :** `POST /api/affectations/contrats`

**Paramètres :**
- `dateSignature` : `2026-11-10`
- `dateDebut` : `2026-12-01`
- `dateFin` : `2026-12-05`

**Résultat attendu :** 201 Created
```json
{
  "idContrat": 2,
  "dateSignature": "2026-11-10",
  "montantTotal": 320.00,
  "valide": true,
  "reservationId": 3,
  "paiements": []
}
```

✅ Un contrat est créé pour la réservation du 01/12 au 05/12 (4 jours x 80.00)

---

### **Test 5 : Créer réservation + contrat en une seule transaction**

**Endpoint :** `POST /api/affectations/reservations-avec-contrat`

**Body JSON :**
```json
{
  "dateDebut": "2026-12-15",
  "dateFin": "2026-12-20",
  "statut": "CONFIRMEE",
  "vehiculeId": 2,
  "clientId": 1,
  "dateSignature": "2026-12-10",
  "montantTotal": 400.00,
  "valide": true
}
```

**Résultat attendu :** 201 Created
```json
{
  "idReservation": 4,
  "dateDebut": "2026-12-15",
  "dateFin": "2026-12-20",
  "statut": "CONFIRMEE",
  "vehiculeId": 2,
  "vehiculeImmatriculation": "TN456",
  "clientId": 1,
  "clientNom": "BenAli",
  "clientPrenom": "Mohamed",
  "contratId": 3
}
```

✅ Réservation ET contrat créés ensemble !

---

## 📊 Vérifications dans MySQL

Après les tests, vérifier dans MySQL Workbench :

```sql
-- Voir les réservations avec leurs clients
SELECT r.id_reservation, r.date_debut, r.date_fin, 
       c.nom, c.prenom
FROM reservation r
LEFT JOIN client c ON r.client_id_client = c.id_client;

-- Voir les véhicules avec leurs équipements
SELECT v.immatriculation, e.libelle
FROM vehicule v
JOIN vehicule_equipements ve ON v.id_vehicule = ve.vehicules_id_vehicule
JOIN equipement e ON ve.equipements_id_equipement = e.id_equipement
WHERE v.id_vehicule = 1;

-- Voir les maintenances
SELECT m.description, m.date_debut, v.immatriculation
FROM maintenance m
JOIN vehicule v ON m.vehicule_id_vehicule = v.id_vehicule;

-- Voir les contrats avec réservations
SELECT co.id_contrat, co.montant_total, 
       r.date_debut, r.date_fin
FROM contrat co
JOIN reservation r ON co.reservation_id_reservation = r.id_reservation;
```

---

## 🎯 Résumé des tests

| Test | Endpoint | Méthode | Vérifie |
|------|----------|---------|---------|
| 1 | `/reservations/{id}/client` | PUT | Affectation client à réservation |
| 2 | `/vehicules/{id}/equipements/{id}` | PUT | Ajout équipement à véhicule |
| 3 | `/maintenances` | POST | Création maintenance par immatriculation |
| 4 | `/contrats` | POST | Création contrat par dates réservation |
| 5 | `/reservations-avec-contrat` | POST | Création atomique réservation+contrat |

---

**Tous les tests devraient passer avec les données insérées ! ✅**
