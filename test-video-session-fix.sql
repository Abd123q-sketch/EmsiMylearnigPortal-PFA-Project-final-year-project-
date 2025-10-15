-- Test script pour vérifier et corriger la table video_session
-- À exécuter dans MySQL Workbench ou en ligne de commande MySQL

-- 1. Vérifier la structure actuelle de la table
DESCRIBE video_session;

-- 2. Vérifier s'il y a des données existantes
SELECT COUNT(*) as nombre_sessions FROM video_session;

-- 3. Si la colonne is_open existe, la renommer en is_active
-- (Cette commande sera exécutée automatiquement par Flyway)
-- ALTER TABLE video_session CHANGE COLUMN is_open is_active BOOLEAN NOT NULL DEFAULT TRUE;

-- 4. Vérifier la structure après correction
-- DESCRIBE video_session;

-- 5. Insérer une session de test pour vérifier que tout fonctionne
-- INSERT INTO video_session (session_id, titre, description, date_debut, enseignant_id, cours_id, is_active) 
-- VALUES ('test-session-123', 'Session de test', 'Description de test', NOW(), 1, 1, TRUE);

-- 6. Vérifier l'insertion
-- SELECT * FROM video_session WHERE session_id = 'test-session-123';

-- 7. Nettoyer la session de test
-- DELETE FROM video_session WHERE session_id = 'test-session-123'; 