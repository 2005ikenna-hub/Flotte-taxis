INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Nze', 'Jean', '+241 06 18 24 71', 'GA-PERMIS-001', 'chauffeur');
INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Obame', 'Marie', '+241 07 42 16 89', 'GA-PERMIS-002', NULL);
INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Komba', 'Paul', '+241 06 55 31 20', 'GA-PERMIS-003', NULL);
INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Mba', 'Alice', '+241 07 11 28 64', 'GA-PERMIS-004', NULL);
INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Biyoghe', 'Claude', '+241 06 72 45 18', 'GA-PERMIS-005', NULL);
INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (FALSE, 'Nguema', 'Sandrine', '+241 07 33 92 05', 'GA-PERMIS-006', NULL);

INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-001-AA', 'Toyota', 'Corolla', 2022, 58420, 'AFFECTE', 12500000);
INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-002-BB', 'Hyundai', 'Accent', 2023, 36280, 'DISPONIBLE', 11500000);
INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-003-CC', 'Suzuki', 'Swift', 2021, 72150, 'EN_MAINTENANCE', 8500000);
INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-004-DD', 'Nissan', 'Almera', 2020, 106840, 'HORS_SERVICE', 9800000);
INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-005-EE', 'Kia', 'Rio', 2024, 18460, 'AFFECTE', 13200000);
INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-006-FG', 'Peugeot', '301', 2022, 49125, 'DISPONIBLE', 10800000);

UPDATE vehicules SET chauffeur_affecte_id =
(SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001')
WHERE immatriculation = 'GA-001-AA';
UPDATE vehicules SET chauffeur_affecte_id =
(SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-004')
WHERE immatriculation = 'GA-005-EE';

INSERT INTO journaux_conduite
(date_debut, date_fin, kilometrage_depart, kilometrage_fin, carburant_depart, carburant_fin,
 kilometres_parcourus, kilometres_courses, passagers_transportes, nombre_courses, chauffeur_id, vehicule_id)
VALUES
(TIMESTAMP '2026-11-30 06:15:00', TIMESTAMP '2026-11-30 18:35:00', 58100, 58420, 92, 38,
 320, 286, 41, 12,
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA')),
(TIMESTAMP '2026-11-29 05:50:00', TIMESTAMP '2026-11-29 17:10:00', 35950, 36280, 88, 32,
 330, 298, 36, 10,
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-002'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB')),
(TIMESTAMP '2026-11-28 06:05:00', TIMESTAMP '2026-11-28 17:25:00', 17980, 18460, 95, 40,
 480, 445, 48, 15,
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-004'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-005-EE')),
(CURRENT_TIMESTAMP, NULL, 58420, NULL, 85, NULL,
 0, 0, 0, 0,
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA')),
(CURRENT_TIMESTAMP, NULL, 18460, NULL, 78, NULL,
 0, 0, 0, 0,
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-004'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-005-EE'));

INSERT INTO courses
(depart, arrivee, kilometres, prix_base, prix_kilometre, tarif, passagers_transportes,
 passagers_sortis, passagers_a_lord, date_course, chauffeur_id, vehicule_id, journal_conduite_id)
VALUES
('Aeroport Leonard Ntumba', 'Glass', 18, 1000, 350, 7300, 3, 3, 0, TIMESTAMP '2026-11-30 07:10:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001') AND date_fin IS NOT NULL ORDER BY date_debut DESC LIMIT 1)),
('Centre-ville', 'Nzeng-Ayong', 14, 800, 300, 5000, 4, 4, 0, TIMESTAMP '2026-11-30 09:25:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001') AND date_fin IS NOT NULL ORDER BY date_debut DESC LIMIT 1)),
('Akanda', 'Rio', 21, 1000, 350, 8350, 5, 5, 0, TIMESTAMP '2026-11-30 12:40:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001') AND date_fin IS NOT NULL ORDER BY date_debut DESC LIMIT 1)),
('Owendo', 'Lambarene', 38, 1500, 400, 16700, 2, 2, 0, TIMESTAMP '2026-11-30 15:05:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001') AND date_fin IS NOT NULL ORDER BY date_debut DESC LIMIT 1)),
('Sabliere', 'Lycée National', 9, 800, 300, 3500, 4, 4, 0, TIMESTAMP '2026-11-29 07:30:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-002'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-002') AND date_fin IS NOT NULL LIMIT 1)),
('PK5', 'Hôpital Jeanne Ebori', 11, 800, 300, 4100, 3, 3, 0, TIMESTAMP '2026-11-29 11:20:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-002'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-002') AND date_fin IS NOT NULL LIMIT 1)),
('Melen', 'Bord de mer', 16, 900, 350, 6500, 5, 5, 0, TIMESTAMP '2026-11-28 08:15:00',
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-004'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-005-EE'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-004') AND date_fin IS NOT NULL LIMIT 1)),
('Gare routiere', 'Charbonnages', 7, 800, 300, 2900, 3, 1, 2, CURRENT_TIMESTAMP,
 (SELECT id FROM chauffeurs WHERE numero_permis = 'GA-PERMIS-001'),
 (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'),
 (SELECT id FROM journaux_conduite WHERE chauffeur_id=(SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001') AND date_fin IS NULL));

INSERT INTO evenements_passagers (porte, direction, date_heure, enregistre_par, course_id)
VALUES
('ARRIERE_DROITE','ENTREE',CURRENT_TIMESTAMP,'chauffeur',
 (SELECT id FROM courses WHERE depart='Gare routiere' AND arrivee='Charbonnages')),
('ARRIERE_GAUCHE','ENTREE',CURRENT_TIMESTAMP,'chauffeur',
 (SELECT id FROM courses WHERE depart='Gare routiere' AND arrivee='Charbonnages')),
('AVANT_DROITE','ENTREE',CURRENT_TIMESTAMP,'chauffeur',
 (SELECT id FROM courses WHERE depart='Gare routiere' AND arrivee='Charbonnages')),
('ARRIERE_DROITE','SORTIE',CURRENT_TIMESTAMP,'chauffeur',
 (SELECT id FROM courses WHERE depart='Gare routiere' AND arrivee='Charbonnages'));

INSERT INTO versements (date_versement, montant_attendu, montant_verse, chauffeur_id)
VALUES
(DATE '2026-11-30', 35000, 35000, (SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001')),
(DATE '2026-11-29', 32000, 28000, (SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-002')),
(DATE '2026-11-28', 30000, 30000, (SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-004')),
(CURRENT_DATE, 36000, 31000, (SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-001')),
(CURRENT_DATE, 34000, 34000, (SELECT id FROM chauffeurs WHERE numero_permis='GA-PERMIS-005'));

INSERT INTO maintenances
(date_planifiee, date_debut, date_fin, description, mecanicien, kilometrage, cout, vehicule_id)
VALUES
(DATE '2026-11-18', DATE '2026-11-18', DATE '2026-11-19', 'Vidange, filtres à huile et contrôle des plaquettes', 'mecanicien', 58000, 95000,
 (SELECT id FROM vehicules WHERE immatriculation='GA-001-AA')),
(DATE '2026-11-27', DATE '2026-11-27', NULL, 'Remplacement des amortisseurs avant et réglage de la géométrie', 'mecanicien', 72150, 180000,
 (SELECT id FROM vehicules WHERE immatriculation='GA-003-CC')),
(DATE '2026-12-08', NULL, NULL, 'Révision périodique 60 000 km et diagnostic moteur', 'mecanicien', 58420, NULL,
 (SELECT id FROM vehicules WHERE immatriculation='GA-001-AA')),
(DATE '2026-11-25', DATE '2026-11-25', NULL, 'Réparation du système de démarrage', 'mecanicien', 106840, NULL,
 (SELECT id FROM vehicules WHERE immatriculation='GA-004-DD'));

INSERT INTO documents (type_document, reference, date_emission, date_expiration, vehicule_id)
VALUES
('Assurance', 'ASS-GA-2026-001', DATE '2026-01-10', DATE '2026-12-15',
 (SELECT id FROM vehicules WHERE immatriculation='GA-001-AA')),
('Visite technique', 'VT-GA-2026-002', DATE '2026-06-15', DATE '2026-12-14',
 (SELECT id FROM vehicules WHERE immatriculation='GA-002-BB')),
('Carte grise', 'CG-GA-2024-003', DATE '2024-05-12', DATE '2027-05-12',
 (SELECT id FROM vehicules WHERE immatriculation='GA-003-CC')),
('Assurance', 'ASS-GA-2026-004', DATE '2026-02-01', DATE '2027-02-01',
 (SELECT id FROM vehicules WHERE immatriculation='GA-004-DD')),
('Visite technique', 'VT-GA-2026-005', DATE '2026-08-20', DATE '2027-08-20',
 (SELECT id FROM vehicules WHERE immatriculation='GA-005-EE')),
('Assurance', 'ASS-GA-2026-006', DATE '2026-03-05', DATE '2026-12-20',
 (SELECT id FROM vehicules WHERE immatriculation='GA-006-FG'));
