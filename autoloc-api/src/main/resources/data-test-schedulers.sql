-- =================================================================
-- Script de données de test pour les Services Planifiés (Schedulers)
-- =================================================================
-- Ce script crée des données spécifiques pour tester :
-- 1. ContratSchedulerService (contrats expirant sous 48h - basé sur date_fin de réservation)
-- 2. VehiculeSchedulerService (libération véhicules + clôture réservations)
-- =================================================================

-- Nettoyer les données de test précédentes (optionnel)
-- DELETE FROM contrat WHERE EXISTS (SELECT 1 FROM reservation WHERE reservation.id_reservation = contrat.reservation_id_reservation AND reservation.lieu_depart = 'TEST-SCHEDULER');
-- DELETE FROM reservation WHERE lieu_depart = 'TEST-SCHEDULER';
-- DELETE FROM client WHERE email LIKE '%scheduler-test.com';

-- =================================================================
-- PARTIE 1 : Données pour ContratSchedulerService
-- =================================================================

-- Client pour les tests de contrats
INSERT INTO client (nom, prenom, num_permis, email, adresse, code_postal, telephone)
VALUES ('TestContrat', 'Alice', 'PERMIS-CONTRAT-001', 'alice.contrat@scheduler-test.com', '10 Rue Contrat', '1001', '71111111');

SET @clientContratId = LAST_INSERT_ID();

-- Utiliser un véhicule existant (changez l'ID si nécessaire)
SET @vehiculeContratId = 1;

-- RÉSERVATION EXPIRANT DANS 1 JOUR (sera détectée par le scheduler)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id_client, vehicule_id_vehicule)
VALUES (
    DATE_SUB(CURDATE(), INTERVAL 5 DAY),    -- Il y a 5 jours
    DATE_ADD(CURDATE(), INTERVAL 1 DAY),    -- Expire demain (< 48h)
    'TEST-SCHEDULER',
    'TEST-SCHEDULER',
    'CONFIRMEE',
    @clientContratId,
    @vehiculeContratId
);

SET @reservationContrat1Id = LAST_INSERT_ID();

-- Contrat associé
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES (
    CURDATE(),
    560.00,
    true,
    @reservationContrat1Id
);

-- RÉSERVATION EXPIRANT DANS 2 JOURS (sera aussi détectée)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id_client, vehicule_id_vehicule)
VALUES (
    DATE_SUB(CURDATE(), INTERVAL 3 DAY),
    DATE_ADD(CURDATE(), INTERVAL 2 DAY),    -- Expire dans 2 jours (= 48h)
    'TEST-SCHEDULER',
    'TEST-SCHEDULER',
    'CONFIRMEE',
    @clientContratId,
    @vehiculeContratId
);

SET @reservationContrat2Id = LAST_INSERT_ID();

-- Contrat associé
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES (
    CURDATE(),
    560.00,
    true,
    @reservationContrat2Id
);

-- Réservation expirant dans 5 jours (ne sera PAS détectée car > 48h)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id_client, vehicule_id_vehicule)
VALUES (
    CURDATE(),
    DATE_ADD(CURDATE(), INTERVAL 5 DAY),    -- Expire dans 5 jours (> 48h)
    'TEST-SCHEDULER',
    'TEST-SCHEDULER',
    'CONFIRMEE',
    @clientContratId,
    @vehiculeContratId
);

SET @reservationContrat3Id = LAST_INSERT_ID();

-- Contrat associé
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES (
    CURDATE(),
    560.00,
    true,
    @reservationContrat3Id
);

-- =================================================================
-- PARTIE 2 : Données pour VehiculeSchedulerService
-- =================================================================

-- Client pour les tests de libération de véhicules
INSERT INTO client (nom, prenom, num_permis, email, adresse, code_postal, telephone)
VALUES ('TestVehicule', 'Bob', 'PERMIS-VEHICULE-001', 'bob.vehicule@scheduler-test.com', '20 Rue Vehicule', '1002', '72222222');

SET @clientVehiculeId = LAST_INSERT_ID();

-- Créer 2 véhicules de test pour simuler des locations terminées
INSERT INTO vehicule (marque, modele, immatriculation, categorie, tarif_journalier, statut)
VALUES 
    ('Peugeot', '208 Test Scheduler', 'SCHED-001-TUN', 'ECONOMIQUE', 90.00, 'LOUE'),
    ('Citroën', 'C3 Test Scheduler', 'SCHED-002-TUN', 'ECONOMIQUE', 95.00, 'LOUE');

SET @vehiculeTest1Id = LAST_INSERT_ID();
SET @vehiculeTest2Id = @vehiculeTest1Id + 1;

-- RÉSERVATION 1 : Terminée hier (sera traitée par le scheduler)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id_client, vehicule_id_vehicule)
VALUES (
    DATE_SUB(CURDATE(), INTERVAL 5 DAY),    -- Il y a 5 jours
    DATE_SUB(CURDATE(), INTERVAL 1 DAY),    -- Hier (date passée)
    'TEST-SCHEDULER',
    'TEST-SCHEDULER',
    'CONFIRMEE',                             -- Statut CONFIRMEE (sera changé à TERMINEE)
    @clientVehiculeId,
    @vehiculeTest1Id
);

SET @reservationTest1Id = LAST_INSERT_ID();

-- RÉSERVATION 2 : Terminée il y a 3 jours (sera aussi traitée)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id_client, vehicule_id_vehicule)
VALUES (
    DATE_SUB(CURDATE(), INTERVAL 7 DAY),    -- Il y a 7 jours
    DATE_SUB(CURDATE(), INTERVAL 3 DAY),    -- Il y a 3 jours (date passée)
    'TEST-SCHEDULER',
    'TEST-SCHEDULER',
    'CONFIRMEE',                             -- Statut CONFIRMEE (sera changé à TERMINEE)
    @clientVehiculeId,
    @vehiculeTest2Id
);

SET @reservationTest2Id = LAST_INSERT_ID();

-- Réservation 3 : En cours mais pas terminée (ne sera PAS traitée)
INSERT INTO reservation (date_debut, date_fin, lieu_depart, lieu_retour, statut, client_id_client, vehicule_id_vehicule)
VALUES (
    DATE_SUB(CURDATE(), INTERVAL 2 DAY),    -- Il y a 2 jours
    DATE_ADD(CURDATE(), INTERVAL 3 DAY),    -- Dans 3 jours (date future)
    'TEST-SCHEDULER',
    'TEST-SCHEDULER',
    'CONFIRMEE',                             -- CONFIRMEE mais date pas passée
    @clientVehiculeId,
    @vehiculeTest1Id
);

-- Contrats associés aux réservations terminées
INSERT INTO contrat (date_signature, montant_total, valide, reservation_id_reservation)
VALUES 
    (CURDATE(), 450.00, true, @reservationTest1Id),
    (CURDATE(), 380.00, true, @reservationTest2Id);

-- =================================================================
-- VÉRIFICATION DES DONNÉES CRÉÉES
-- =================================================================

-- Vérifier les contrats dont la réservation expire sous 48h
SELECT 
    'CONTRATS DONT LA RESERVATION EXPIRE SOUS 48H' AS verification,
    c.id_contrat,
    r.id_reservation,
    r.date_fin,
    DATEDIFF(r.date_fin, CURDATE()) AS jours_restants
FROM contrat c
INNER JOIN reservation r ON c.reservation_id_reservation = r.id_reservation
WHERE r.date_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 2 DAY)
  AND r.lieu_depart = 'TEST-SCHEDULER';

-- Vérifier les réservations à terminer et véhicules à libérer
SELECT 
    'RESERVATIONS A TERMINER' AS verification,
    r.id_reservation,
    r.date_fin,
    r.statut AS reservation_statut,
    v.id_vehicule,
    v.immatriculation,
    v.statut AS vehicule_statut,
    CASE 
        WHEN r.date_fin < CURDATE() AND r.statut = 'CONFIRMEE' THEN '✅ Sera traitée'
        ELSE '❌ Ne sera pas traitée'
    END AS sera_traitee
FROM reservation r
LEFT JOIN vehicule v ON r.vehicule_id_vehicule = v.id_vehicule
WHERE r.lieu_depart = 'TEST-SCHEDULER';

-- =================================================================
-- RÉSUMÉ
-- =================================================================
SELECT 
    '✅ DONNÉES DE TEST CRÉÉES AVEC SUCCÈS' AS message,
    CONCAT(
        '- ', 
        (SELECT COUNT(*) 
         FROM contrat c 
         INNER JOIN reservation r ON c.reservation_id_reservation = r.id_reservation 
         WHERE r.date_fin BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 2 DAY)
           AND r.lieu_depart = 'TEST-SCHEDULER'),
        ' contrat(s) dont la réservation expire sous 48h'
    ) AS contrats,
    CONCAT(
        '- ',
        (SELECT COUNT(*) FROM reservation WHERE lieu_depart = 'TEST-SCHEDULER' AND statut = 'CONFIRMEE' AND date_fin < CURDATE()),
        ' réservation(s) à terminer'
    ) AS reservations,
    CONCAT(
        '- ',
        (SELECT COUNT(*) FROM vehicule WHERE immatriculation LIKE 'SCHED-%' AND statut = 'LOUE'),
        ' véhicule(s) à libérer'
    ) AS vehicules;

-- =================================================================
-- NOTES
-- =================================================================
-- Après exécution du VehiculeSchedulerService :
-- - Les réservations avec date_fin < CURDATE() et statut CONFIRMEE passeront à TERMINEE
-- - Les véhicules associés passeront à statut DISPONIBLE
--
-- Après exécution du ContratSchedulerService :
-- - Vous verrez dans les logs les contrats dont la réservation expire dans les 48h
--
-- Pour retester, vous pouvez réexécuter ce script ou modifier les dates :
-- UPDATE reservation SET date_fin = DATE_ADD(CURDATE(), INTERVAL 1 DAY) WHERE id_reservation = X;
-- UPDATE reservation SET date_fin = DATE_SUB(CURDATE(), INTERVAL 1 DAY), statut = 'CONFIRMEE' WHERE id_reservation = Y;
-- =================================================================
