-- ============================================================================
-- Script SQL de données de test pour AutoLoc
-- Exécuter ce script dans MySQL Workbench après avoir créé la base autoloc_db
-- ============================================================================

USE autoloc_db;

-- ATTENTION : ce bloc EFFACE TOUTES les données de la base autoloc_db avant d'insérer les données de test
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE paiement;
TRUNCATE TABLE contrat;
TRUNCATE TABLE reservation;
TRUNCATE TABLE maintenance;
TRUNCATE TABLE vehicule_equipements;
TRUNCATE TABLE equipement;
TRUNCATE TABLE vehicule;
TRUNCATE TABLE employe;
TRUNCATE TABLE client;
TRUNCATE TABLE agence;
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- 1. AGENCES
-- ============================================================================
INSERT INTO agence (id_agence, nom, ville, adresse, telephone) VALUES
(1, 'Agence Tunis Centre', 'Tunis', 'Avenue Habib Bourguiba', '+216 71 123 456'),
(2, 'Agence Sfax', 'Sfax', 'Rue de la République', '+216 74 234 567');

-- ============================================================================
-- 2. CLIENTS
-- ============================================================================
INSERT INTO client (id_client, nom, prenom, email, telephone, num_permis, date_inscription) VALUES
(1, 'BenAli', 'Mohamed', 'mohamed.benali@email.com', '+216 20 111 222', 'TN123456', '2026-01-15'),
(2, 'fedi', 'boulehmi', 'fedi.boulehmi@email.com', '+216 20 333 444', 'TN789012', '2026-02-20');

-- ============================================================================
-- 3. EMPLOYÉS
-- ============================================================================
INSERT INTO employe (id_employe, nom, prenom, role, agence_id_agence) VALUES
(1, 'Trabelsi', 'Salah', 'MANAGER', 1),
(2, 'Jebali', 'Fatma', 'AGENT', 1);

-- ============================================================================
-- 4. EQUIPEMENTS
-- ============================================================================
INSERT INTO equipement (id_equipement, libelle) VALUES
(1, 'GPS'),
(2, 'Climatisation'),
(3, 'Siège bébé'),
(4, 'Bluetooth');

-- ============================================================================
-- 5. VEHICULES
-- ============================================================================
INSERT INTO vehicule (id_vehicule, immatriculation, marque, modele, categorie, tarif_journalier, statut, agence_id_agence) VALUES
(1, 'TN123', 'Renault', 'Clio', 'CITADINE', 50.00, 'DISPONIBLE', 1),
(2, 'TN456', 'Peugeot', '308', 'BERLINE', 80.00, 'DISPONIBLE', 1),
(3, 'TN789', 'Mercedes', 'Classe C', 'BERLINE', 150.00, 'MAINTENANCE', 2);

-- ============================================================================
-- 6. RESERVATIONS (sans client pour test affectation)
-- ============================================================================
INSERT INTO reservation (id_reservation, date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client) VALUES
(1, '2026-11-15', '2026-11-20', 'EN_ATTENTE', 1, NULL),  -- Pas de client => pour test affectation
(2, '2026-11-25', '2026-11-30', 'CONFIRMEE', 2, 1),
(3, '2026-12-01', '2026-12-05', 'EN_ATTENTE', 2, NULL);  -- Pas de client => pour test affectation

-- ============================================================================
-- 7. MAINTENANCES
-- ============================================================================
INSERT INTO maintenance (id_maintenance, date_debut, date_fin, description, vehicule_id_vehicule) VALUES
(1, '2026-11-01', '2026-11-03', 'Révision complète', 3);

-- ============================================================================
-- 8. CONTRATS
-- ============================================================================
INSERT INTO contrat (id_contrat, date_signature, montant_total, valide, reservation_id_reservation) VALUES
(1, '2026-11-10', 400.00, true, 2);

-- ============================================================================
-- 9. PAIEMENTS
-- ============================================================================
INSERT INTO paiement (id_paiement, montant, date_paiement, mode_paiement, contrat_id_contrat) VALUES
(1, 200.00, '2026-11-10', 'CARTE', 1),
(2, 200.00, '2026-11-18', 'ESPECES', 1);

-- ============================================================================
-- 10. ASSOCIATIONS VEHICULE-EQUIPEMENT
-- ============================================================================
INSERT INTO vehicule_equipements (vehicules_id_vehicule, equipements_id_equipement) VALUES
(1, 1),  -- Renault Clio a GPS
(1, 2),  -- Renault Clio a Climatisation
(2, 1),  -- Peugeot 308 a GPS
(2, 2),  -- Peugeot 308 a Climatisation
(2, 4);  -- Peugeot 308 a Bluetooth

-- ============================================================================
-- VERIFICATION
-- ============================================================================
SELECT 'Données insérées avec succès !' as Message;
SELECT COUNT(*) as 'Nb Agences' FROM agence;
SELECT COUNT(*) as 'Nb Clients' FROM client;
SELECT COUNT(*) as 'Nb Véhicules' FROM vehicule;
SELECT COUNT(*) as 'Nb Réservations' FROM reservation;
SELECT COUNT(*) as 'Nb Equipements' FROM equipement;
