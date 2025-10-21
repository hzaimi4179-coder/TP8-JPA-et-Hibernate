-- Script de migration pour la version 2.0 de l'application "Réservation de salles"
-- À exécuter sur une base de données existante pour la mettre à jour

-- 1. Sauvegarde des données existantes (à exécuter avant la migration)
CREATE TABLE IF NOT EXISTS backup_utilisateurs AS SELECT * FROM utilisateurs;
CREATE TABLE IF NOT EXISTS backup_salles AS SELECT * FROM salles;
CREATE TABLE IF NOT EXISTS backup_reservations AS SELECT * FROM reservations;
CREATE TABLE IF NOT EXISTS backup_equipements AS SELECT * FROM equipements;
CREATE TABLE IF NOT EXISTS backup_salle_equipement AS SELECT * FROM salle_equipement;

-- 2. Ajout de nouvelles colonnes aux tables existantes

-- Table utilisateurs: ajout de la colonne departement
ALTER TABLE utilisateurs ADD COLUMN IF NOT EXISTS departement VARCHAR(100);

-- Table salles: ajout des colonnes numero et version
ALTER TABLE salles ADD COLUMN IF NOT EXISTS numero VARCHAR(20);
ALTER TABLE salles ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Table equipements: ajout des colonnes reference et version
ALTER TABLE equipements ADD COLUMN IF NOT EXISTS reference VARCHAR(50);
ALTER TABLE equipements ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Table reservations: ajout des colonnes statut et version
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS statut VARCHAR(20) DEFAULT 'CONFIRMEE';
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- 3. Mise à jour des données existantes

-- Mise à jour des numéros de salle basés sur le nom (extraction du numéro à partir du nom)
UPDATE salles SET numero = SUBSTRING(nom FROM '[A-Za-z]+([0-9]+)' FOR 1) WHERE numero IS NULL;

-- Mise à jour des statuts de réservation (toutes confirmées par défaut)
UPDATE reservations SET statut = 'CONFIRMEE' WHERE statut IS NULL;
