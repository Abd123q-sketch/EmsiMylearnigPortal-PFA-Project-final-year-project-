-- SUPPRESSION DE is_open ET UTILISATION DE is_active
-- À exécuter dans MySQL Workbench ou phpMyAdmin

USE emsimylearning;

-- 1. Vérifier la structure actuelle
DESCRIBE video_session;

-- 2. Supprimer la colonne is_open si elle existe
ALTER TABLE video_session DROP COLUMN IF EXISTS is_open;

-- 3. S'assurer que la colonne is_active existe avec la bonne structure
-- Si la colonne is_active n'existe pas, la créer
ALTER TABLE video_session ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;

-- 4. Vérifier la structure finale
DESCRIBE video_session;

-- 5. Vérifier qu'il n'y a pas d'erreurs
SELECT COUNT(*) as nombre_sessions FROM video_session; 