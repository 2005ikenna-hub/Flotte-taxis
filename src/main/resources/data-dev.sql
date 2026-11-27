INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Nze', 'Jean', '+241 00 11 22 33', 'PERMIS-001', 'chauffeur');

INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Obame', 'Marie', '+241 00 44 55 66', 'PERMIS-002', NULL);

INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Komba', 'Paul', '+241 00 77 88 99', 'PERMIS-003', NULL);

INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Mba', 'Alice', '+241 01 22 33 44', 'PERMIS-004', NULL);

INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-001-AA', 'Toyota', 'Corolla', 2022, 45000, 'AFFECTE', 12500000);

INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-002-BB', 'Hyundai', 'Accent', 2023, 28068, 'DISPONIBLE', 11500000);

INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-003-CC', 'Suzuki', 'Swift', 2021, 72000, 'EN_MAINTENANCE', 8500000);

INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut, valeur_achat)
VALUES ('GA-004-DD', 'Nissan', 'Versa', 2020, 106000, 'HORS_SERVICE', 9800000);

INSERT INTO journaux_conduite
    (date_debut, date_fin, kilometrage_depart, kilometrage_fin, carburant_depart, carburant_fin,
     kilometres_parcourus, kilometres_courses, passagers_transportes, nombre_courses, chauffeur_id, vehicule_id)
VALUES
    (TIMESTAMP '2026-11-23 06:30:00', TIMESTAMP '2026-11-23 16:00:00', 28000, 28068, 90, 35,
     68, 20, 6, 2,
     (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-002'),
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'));

INSERT INTO journaux_conduite
    (date_debut, date_fin, kilometrage_depart, carburant_depart, kilometres_parcourus,
     kilometres_courses, passagers_transportes, nombre_courses, chauffeur_id, vehicule_id)
VALUES
    (CURRENT_TIMESTAMP, NULL, 45000, 85, 0, 0, 3, 1,
     (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-001'),
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'));

INSERT INTO courses
    (depart, arrivee, kilometres, prix_base, prix_kilometre, tarif, passagers_transportes,
     passagers_sortis, passagers_a_lord, date_course, chauffeur_id, vehicule_id, journal_conduite_id)
VALUES
    ('Aeroport Leon Mba', 'Centre-ville', 12, 500, 200, 2900, 2, 2, 0,
     TIMESTAMP '2026-11-23 08:15:00',
     (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-002'),
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'),
     (SELECT id FROM journaux_conduite WHERE chauffeur_id =
        (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-002')
        AND date_debut = TIMESTAMP '2026-11-23 06:30:00'));

INSERT INTO courses
    (depart, arrivee, kilometres, prix_base, prix_kilometre, tarif, passagers_transportes,
     passagers_sortis, passagers_a_lord, date_course, chauffeur_id, vehicule_id, journal_conduite_id)
VALUES
    ('Nzeng-Ayong', 'Louis', 8, 500, 200, 2100, 4, 4, 0,
     TIMESTAMP '2026-11-23 10:45:00',
     (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-002'),
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'),
     (SELECT id FROM journaux_conduite WHERE chauffeur_id =
        (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-002')
        AND date_debut = TIMESTAMP '2026-11-23 06:30:00'));

INSERT INTO courses
    (depart, arrivee, kilometres, prix_base, prix_kilometre, tarif, passagers_transportes,
     passagers_sortis, passagers_a_lord, date_course, chauffeur_id, vehicule_id, journal_conduite_id)
VALUES
    ('Gare routiere', 'Glass', 5, 500, 200, 1500, 3, 1, 2,
     CURRENT_TIMESTAMP,
     (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-001'),
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'),
     (SELECT id FROM journaux_conduite WHERE chauffeur_id =
        (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-001')
        AND date_fin IS NULL));

INSERT INTO evenements_passagers (porte, direction, date_heure, enregistre_par, course_id)
VALUES ('ARRIERE_DROITE', 'ENTREE', CURRENT_TIMESTAMP, 'chauffeur',
        (SELECT id FROM courses WHERE depart = 'Gare routiere' AND arrivee = 'Glass'));

INSERT INTO evenements_passagers (porte, direction, date_heure, enregistre_par, course_id)
VALUES ('ARRIERE_GAUCHE', 'ENTREE', CURRENT_TIMESTAMP, 'chauffeur',
        (SELECT id FROM courses WHERE depart = 'Gare routiere' AND arrivee = 'Glass'));

INSERT INTO evenements_passagers (porte, direction, date_heure, enregistre_par, course_id)
VALUES ('AVANT_DROITE', 'ENTREE', CURRENT_TIMESTAMP, 'chauffeur',
        (SELECT id FROM courses WHERE depart = 'Gare routiere' AND arrivee = 'Glass'));

INSERT INTO evenements_passagers (porte, direction, date_heure, enregistre_par, course_id)
VALUES ('ARRIERE_DROITE', 'SORTIE', CURRENT_TIMESTAMP, 'chauffeur',
        (SELECT id FROM courses WHERE depart = 'Gare routiere' AND arrivee = 'Glass'));

INSERT INTO versements (date_versement, montant_attendu, montant_verse, chauffeur_id)
VALUES (DATE '2026-11-23', 25000, 25000,
        (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-002'));

INSERT INTO versements (date_versement, montant_attendu, montant_verse, chauffeur_id)
VALUES (CURRENT_DATE, 18000, 15000,
        (SELECT id FROM chauffeurs WHERE numero_permis = 'PERMIS-001'));

INSERT INTO maintenances
    (date_planifiee, date_debut, date_fin, description, mecanicien, kilometrage, cout, vehicule_id)
VALUES
    (DATE '2026-11-10', DATE '2026-11-10', DATE '2026-11-11',
     'Vidange et remplacement des filtres', 'mecanicien', 44800, 75000,
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'));

INSERT INTO maintenances
    (date_planifiee, date_debut, date_fin, description, mecanicien, kilometrage, cout, vehicule_id)
VALUES
    (DATE '2026-11-20', DATE '2026-11-20', NULL,
     'Reparation du systeme de freinage', 'mecanicien', 72000, NULL,
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-003-CC'));

INSERT INTO maintenances
    (date_planifiee, date_debut, date_fin, description, mecanicien, kilometrage, cout, vehicule_id)
VALUES
    (DATE '2026-12-05', NULL, NULL,
     'Controle technique et revision', 'mecanicien', 28068, NULL,
     (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'));

INSERT INTO documents (type_document, reference, date_emission, date_expiration, vehicule_id)
VALUES ('Assurance', 'ASS-2026-001', DATE '2026-01-01', DATE '2026-12-15',
        (SELECT id FROM vehicules WHERE immatriculation = 'GA-001-AA'));

INSERT INTO documents (type_document, reference, date_emission, date_expiration, vehicule_id)
VALUES ('Visite technique', 'VIS-2025-002', DATE '2024-12-01', DATE '2025-12-01',
        (SELECT id FROM vehicules WHERE immatriculation = 'GA-002-BB'));

INSERT INTO documents (type_document, reference, date_emission, date_expiration, vehicule_id)
VALUES ('Carte grise', 'CG-2024-003', DATE '2024-05-01', DATE '2027-05-01',
        (SELECT id FROM vehicules WHERE immatriculation = 'GA-003-CC'));

INSERT INTO documents (type_document, reference, date_emission, date_expiration, vehicule_id)
VALUES ('Assurance', 'ASS-2026-004', DATE '2026-03-01', DATE '2027-03-01',
        (SELECT id FROM vehicules WHERE immatriculation = 'GA-004-DD'));
