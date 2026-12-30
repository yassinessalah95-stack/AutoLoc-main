-- =================================================================
-- Données de test pour les services planifiés (schedulers)
-- =================================================================
-- 1. ContratSchedulerService  : contrats dont la réservation se termine sous 48h
-- 2. VehiculeSchedulerService : clôture des réservations et libération des véhicules
--
-- Le script peut être réexécuté : il ne supprime que ses propres données
-- (clients '...@scheduler-test.com' et véhicules 'SCHED-...').
-- =================================================================

USE autoloc_db;

-- Nettoyage des données d'une exécution précédente
DELETE c FROM contrat c
    JOIN reservation r ON c.reservation_id_reservation = r.id_reservation
    JOIN client cl ON r.client_id_client = cl.id_client
    WHERE cl.email LIKE '%@scheduler-test.com';
DELETE r FROM reservation r
    JOIN client cl ON r.client_id_client = cl.id_client
    WHERE cl.email LIKE '%@scheduler-test.com';
DELETE FROM client WHERE email LIKE '%@scheduler-test.com';
DELETE FROM vehicule WHERE immatriculation LIKE 'SCHED-%';

-- =================================================================
-- CLIENTS ET VÉHICULES
-- =================================================================
INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('TestContrat', 'Alice', 'alice.contrat@scheduler-test.com', '71111111', 'PERMIS-CONTRAT-001', CURDATE());
SET @clientContratId = LAST_INSERT_ID();

INSERT INTO client (nom, prenom, email, telephone, num_permis, date_inscription)
VALUES ('TestVehicule', 'Bob', 'bob.vehicule@scheduler-test.com', '72222222', 'PERMIS-VEHICULE-001', CURDATE());
SET @clientVehiculeId = LAST_INSERT_ID();

INSERT INTO vehicule (immatriculation, marque, modele, categorie, tarif_journalier, statut) VALUES
('SCHED-001-TUN', 'Peugeot', '208',    'CITADINE', 90.00,  'LOUE'),
('SCHED-002-TUN', 'Citroën', 'C3',     'CITADINE', 95.00,  'LOUE'),
('SCHED-003-TUN', 'Renault', 'Megane', 'BERLINE',  110.00, 'LOUE'),
('SCHED-004-TUN', 'Dacia',   'Duster', 'SUV',      120.00, 'LOUE'),
('SCHED-005-TUN', 'Fiat',    'Doblo',  'UTILITAIRE', 100.00, 'MAINTENANCE');
SET @v1 = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SCHED-001-TUN');
SET @v2 = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SCHED-002-TUN');
SET @v3 = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SCHED-003-TUN');
SET @v4 = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SCHED-004-TUN');
SET @v5 = (SELECT id_vehicule FROM vehicule WHERE immatriculation = 'SCHED-005-TUN');

-- =================================================================
-- PARTIE 1 : ContratSchedulerService
-- =================================================================
-- Se termine demain : détecté
INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule)
VALUES (CURDATE() - INTERVAL 5 DAY, CURDATE() + INTERVAL 1 DAY, 'CONFIRMEE', @clientContratId, @v3);
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES (CURDATE(), 660.00, true, LAST_INSERT_ID());

-- Se termine dans 2 jours : détecté
INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule)
VALUES (CURDATE() - INTERVAL 3 DAY, CURDATE() + INTERVAL 2 DAY, 'CONFIRMEE', @clientContratId, @v4);
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES (CURDATE(), 600.00, true, LAST_INSERT_ID());

-- Se termine dans 15 jours : NON détecté
INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule)
VALUES (CURDATE() + INTERVAL 10 DAY, CURDATE() + INTERVAL 15 DAY, 'CONFIRMEE', @clientContratId, @v4);
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES (CURDATE(), 600.00, true, LAST_INSERT_ID());

-- =================================================================
-- PARTIE 2 : VehiculeSchedulerService
-- =================================================================
-- Terminée hier : réservation -> TERMINEE, véhicule SCHED-001 -> DISPONIBLE
INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule)
VALUES (CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL 1 DAY, 'CONFIRMEE', @clientVehiculeId, @v1);

-- Terminée il y a 3 jours : réservation -> TERMINEE, véhicule SCHED-002 -> DISPONIBLE
INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule)
VALUES (CURDATE() - INTERVAL 7 DAY, CURDATE() - INTERVAL 3 DAY, 'CONFIRMEE', @clientVehiculeId, @v2);

-- Terminée, mais véhicule en maintenance : réservation -> TERMINEE, SCHED-005 reste MAINTENANCE
INSERT INTO reservation (date_debut, date_fin, statut, client_id_client, vehicule_id_vehicule)
VALUES (CURDATE() - INTERVAL 9 DAY, CURDATE() - INTERVAL 6 DAY, 'CONFIRMEE', @clientVehiculeId, @v5);

-- =================================================================
-- VÉRIFICATION (à relancer après l'exécution des schedulers)
-- =================================================================
SELECT r.id_reservation, r.date_debut, r.date_fin, r.statut AS reservation_statut,
       v.immatriculation, v.statut AS vehicule_statut, c.id_contrat
FROM reservation r
JOIN client cl ON r.client_id_client = cl.id_client
JOIN vehicule v ON r.vehicule_id_vehicule = v.id_vehicule
LEFT JOIN contrat c ON c.reservation_id_reservation = r.id_reservation
WHERE cl.email LIKE '%@scheduler-test.com'
ORDER BY r.date_fin;
