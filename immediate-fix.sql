-- CORRECTION IMMÉDIATE - À exécuter dans MySQL Workbench ou phpMyAdmin

USE emsimylearning;

-- 1. Vérifier la structure actuelle
DESCRIBE video_session;

-- 2. Renommer la colonne is_open en is_active
ALTER TABLE video_session CHANGE COLUMN is_open is_active BOOLEAN NOT NULL DEFAULT TRUE;

-- 3. Vérifier que la correction a fonctionné
DESCRIBE video_session;

-- 4. Vérifier qu'il n'y a pas d'autres problèmes
SELECT COUNT(*) as nombre_sessions FROM video_session; 