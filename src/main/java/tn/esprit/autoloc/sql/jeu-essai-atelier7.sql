-- A executer une fois dans MySQL (base autoloc_db) AVANT les tests Postman.
-- Il n'existe pas encore de controleur pour Equipement ni pour Reservation seule.

INSERT INTO equipement (libelle) VALUES ('GPS'), ('Siege bebe');

-- Une reservation EN_ATTENTE SANS contrat (pour tester l'affectation d'un contrat).
-- Prerequis : au moins un client et un vehicule en base (crees par l'API).
INSERT INTO reservation (date_debut, date_fin, statut, vehicule_id_vehicule, client_id_client)
SELECT '2027-03-01', '2027-03-05', 'EN_ATTENTE',
       (SELECT MIN(id_vehicule) FROM vehicule),
       (SELECT MIN(id_client) FROM client);
