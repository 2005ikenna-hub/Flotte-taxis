CREATE DATABASE IF NOT EXISTS flotte_taxis
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE flotte_taxis;

CREATE TABLE IF NOT EXISTS chauffeurs (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    telephone VARCHAR(255),
    numero_permis VARCHAR(255) UNIQUE,
    nom_utilisateur VARCHAR(255) UNIQUE,
    photo_filename VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS vehicules (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    immatriculation VARCHAR(255) NOT NULL UNIQUE,
    marque VARCHAR(255) NOT NULL,
    modele VARCHAR(255) NOT NULL,
    annee INT,
    kilometrage INT,
    statut VARCHAR(40) NOT NULL,
    valeur_achat DECIMAL(12, 2),
    photo_filename VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS journaux_conduite (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    date_debut DATETIME NOT NULL,
    date_fin DATETIME,
    kilometrage_depart INT NOT NULL,
    kilometrage_fin INT,
    carburant_depart INT NOT NULL,
    carburant_fin INT,
    kilometres_parcourus BIGINT,
    kilometres_courses BIGINT,
    passagers_transportes BIGINT,
    nombre_courses BIGINT,
    chauffeur_id BIGINT NOT NULL,
    vehicule_id BIGINT NOT NULL,
    INDEX idx_journal_chauffeur_actif (chauffeur_id, date_fin),
    INDEX idx_journal_vehicule_actif (vehicule_id, date_fin),
    CONSTRAINT fk_journal_chauffeur FOREIGN KEY (chauffeur_id) REFERENCES chauffeurs(id),
    CONSTRAINT fk_journal_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicules(id)
);

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    depart VARCHAR(255) NOT NULL,
    arrivee VARCHAR(255) NOT NULL,
    kilometres INT,
    prix_base DECIMAL(12, 2),
    prix_kilometre DECIMAL(12, 2),
    tarif DECIMAL(12, 2),
    passagers_transportes INT NOT NULL DEFAULT 0,
    passagers_sortis INT NOT NULL DEFAULT 0,
    passagers_a_lord INT NOT NULL DEFAULT 0,
    date_course DATETIME NOT NULL,
    chauffeur_id BIGINT NOT NULL,
    vehicule_id BIGINT NOT NULL,
    journal_conduite_id BIGINT,
    CONSTRAINT fk_course_chauffeur FOREIGN KEY (chauffeur_id) REFERENCES chauffeurs(id),
    CONSTRAINT fk_course_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicules(id),
    CONSTRAINT fk_course_journal FOREIGN KEY (journal_conduite_id) REFERENCES journaux_conduite(id)
);

CREATE TABLE IF NOT EXISTS evenements_passagers (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    porte VARCHAR(40) NOT NULL,
    direction VARCHAR(20) NOT NULL,
    date_heure DATETIME NOT NULL,
    enregistre_par VARCHAR(255) NOT NULL,
    course_id BIGINT NOT NULL,
    CONSTRAINT fk_evenement_course FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE IF NOT EXISTS versements (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    date_versement DATE NOT NULL,
    montant_attendu DECIMAL(12, 2),
    montant_verse DECIMAL(12, 2),
    chauffeur_id BIGINT NOT NULL,
    CONSTRAINT fk_versement_chauffeur FOREIGN KEY (chauffeur_id) REFERENCES chauffeurs(id)
);

CREATE TABLE IF NOT EXISTS maintenances (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    date_planifiee DATE,
    date_debut DATE,
    date_fin DATE,
    description VARCHAR(255),
    mecanicien VARCHAR(255),
    kilometrage INT,
    cout DECIMAL(12, 2),
    vehicule_id BIGINT NOT NULL,
    CONSTRAINT fk_maintenance_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicules(id)
);

CREATE TABLE IF NOT EXISTS documents (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    type_document VARCHAR(255) NOT NULL,
    reference VARCHAR(255) NOT NULL,
    date_emission DATE NOT NULL,
    date_expiration DATE NOT NULL,
    vehicule_id BIGINT NOT NULL,
    CONSTRAINT fk_document_vehicule FOREIGN KEY (vehicule_id) REFERENCES vehicules(id)
);

CREATE TABLE IF NOT EXISTS journaux_actions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nom_utilisateur VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    cible VARCHAR(255) NOT NULL,
    date_action DATETIME NOT NULL,
    INDEX idx_journal_action_date (date_action)
);

INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis, nom_utilisateur)
VALUES (TRUE, 'Nze', 'Jean', '+241 00 00 00 01', 'PERMIS-001', 'chauffeur')
ON DUPLICATE KEY UPDATE nom = VALUES(nom), nom_utilisateur = VALUES(nom_utilisateur);

INSERT INTO chauffeurs (actif, nom, prenom, telephone, numero_permis)
VALUES (TRUE, 'Obame', 'Marie', '+241 00 00 00 02', 'PERMIS-002')
ON DUPLICATE KEY UPDATE nom = VALUES(nom);

INSERT INTO vehicules (immatriculation, marque, modele, annee, kilometrage, statut)
VALUES ('GA-001-AA', 'Toyota', 'Corolla', 2022, 45000, 'DISPONIBLE')
ON DUPLICATE KEY UPDATE marque = VALUES(marque);
