-- ============================================================
-- Script SQL - Gestion Location Matériel Informatique
-- Base de données : MySQL
-- Projet : MVP Centre de location (MVC, JDBC, pas d'ORM)
-- ============================================================

-- Création de la base de données
DROP DATABASE IF EXISTS gestion_location;
CREATE DATABASE gestion_location
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE gestion_location;

-- ============================================================
-- TABLE CLIENT
-- ============================================================
CREATE TABLE client (
  id_client     INT AUTO_INCREMENT PRIMARY KEY,
  nom           VARCHAR(100) NOT NULL,
  prenom        VARCHAR(100) NOT NULL,
  email         VARCHAR(255) NOT NULL,
  telephone     VARCHAR(20),
  CONSTRAINT uq_client_email UNIQUE (email)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE MATERIEL
-- ============================================================
CREATE TABLE materiel (
  id_materiel         INT AUTO_INCREMENT PRIMARY KEY,
  nom                 VARCHAR(150) NOT NULL,
  categorie           VARCHAR(100) NOT NULL,
  quantite_disponible INT NOT NULL DEFAULT 0,
  etat                ENUM('Disponible', 'Loué', 'Maintenance') NOT NULL DEFAULT 'Disponible',
  CONSTRAINT chk_quantite CHECK (quantite_disponible >= 0)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE LOCATION
-- ============================================================
CREATE TABLE location (
  id_location        INT AUTO_INCREMENT PRIMARY KEY,
  id_client          INT NOT NULL,
  id_materiel        INT NOT NULL,
  date_location      DATE NOT NULL,
  date_retour_prevue DATE NOT NULL,
  date_retour_reelle  DATE,
  statut             ENUM('EN_COURS', 'RETOURNE', 'EN_RETARD') NOT NULL DEFAULT 'EN_COURS',
  CONSTRAINT fk_location_client   FOREIGN KEY (id_client)   REFERENCES client(id_client)   ON DELETE RESTRICT,
  CONSTRAINT fk_location_materiel FOREIGN KEY (id_materiel) REFERENCES materiel(id_materiel) ON DELETE RESTRICT,
  CONSTRAINT chk_dates_location CHECK (date_retour_prevue >= date_location)
) ENGINE=InnoDB;

-- Index pour les recherches et jointures
CREATE INDEX idx_location_client   ON location(id_client);
CREATE INDEX idx_location_materiel ON location(id_materiel);
CREATE INDEX idx_location_statut    ON location(statut);
CREATE INDEX idx_location_dates    ON location(date_location, date_retour_prevue);

-- ============================================================
-- Données de test (optionnel)
-- ============================================================
INSERT INTO client (nom, prenom, email, telephone) VALUES
  ('Dupont', 'Jean', 'jean.dupont@email.com', '0612345678'),
  ('Martin', 'Marie', 'marie.martin@email.com', '0698765432');

INSERT INTO materiel (nom, categorie, quantite_disponible, etat) VALUES
  ('Laptop Dell XPS 15', 'Ordinateur portable', 5, 'Disponible'),
  ('Écran 24 pouces', 'Écran', 10, 'Disponible'),
  ('Clavier mécanique', 'Périphérique', 8, 'Disponible');
