-- Script pour réparer la migration Flyway échouée
-- À exécuter dans MySQL Workbench ou en ligne de commande MySQL

-- 1. Vérifier l'état des migrations Flyway
SELECT * FROM flyway_schema_history ORDER BY installed_rank;

-- 2. Marquer la migration V2 comme réussie (si elle a échoué)
-- Remplacer 'FAILED' par 'SUCCESS' pour la migration V2
UPDATE flyway_schema_history 
SET success = 1 
WHERE version = '2' AND success = 0;

-- 3. Vérifier que la migration V2 est maintenant marquée comme réussie
SELECT version, description, success, installed_on 
FROM flyway_schema_history 
WHERE version = '2';

-- 4. Vérifier l'état global des migrations
SELECT version, description, success, installed_on 
FROM flyway_schema_history 
ORDER BY installed_rank;

-- 5. Si nécessaire, nettoyer les migrations échouées
-- DELETE FROM flyway_schema_history WHERE success = 0;

-- 6. Vérifier la structure de la table video_session
DESCRIBE video_session;

-- 7. Si la colonne is_open existe, la renommer manuellement
-- ALTER TABLE video_session CHANGE COLUMN is_open is_active BOOLEAN NOT NULL DEFAULT TRUE; 