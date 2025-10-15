-- Script manuel pour corriger la table video_session
-- À exécuter dans MySQL Workbench ou en ligne de commande MySQL

USE emsimylearning;

-- 1. Vérifier si la table video_session existe
SHOW TABLES LIKE 'video_session';

-- 2. Si la table n'existe pas, la créer
CREATE TABLE IF NOT EXISTS video_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(255) NOT NULL UNIQUE,
    titre VARCHAR(255) NOT NULL,
    description TEXT,
    date_debut DATETIME NOT NULL,
    date_fin DATETIME NULL,
    enseignant_id BIGINT NOT NULL,
    cours_id BIGINT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (enseignant_id) REFERENCES enseignant(id),
    FOREIGN KEY (cours_id) REFERENCES cours(id)
);

-- 3. Si la table existe mais avec la colonne is_open, la renommer
-- Vérifier d'abord si la colonne is_open existe
SELECT COLUMN_NAME 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = 'emsimylearning' 
AND TABLE_NAME = 'video_session' 
AND COLUMN_NAME = 'is_open';

-- Si la colonne is_open existe, la renommer en is_active
-- ALTER TABLE video_session CHANGE COLUMN is_open is_active BOOLEAN NOT NULL DEFAULT TRUE;

-- 4. Vérifier la structure finale de la table
DESCRIBE video_session;

-- 5. Créer la table de liaison pour les participants si elle n'existe pas
CREATE TABLE IF NOT EXISTS video_session_participants (
    session_id BIGINT NOT NULL,
    etudiant_id BIGINT NOT NULL,
    PRIMARY KEY (session_id, etudiant_id),
    FOREIGN KEY (session_id) REFERENCES video_session(id),
    FOREIGN KEY (etudiant_id) REFERENCES etudiant(id)
);

-- 6. Vérifier que toutes les tables sont créées
SHOW TABLES LIKE 'video_session%';

-- 7. Insérer une session de test pour vérifier que tout fonctionne
-- INSERT INTO video_session (session_id, titre, description, date_debut, enseignant_id, cours_id, is_active) 
-- VALUES ('test-session-123', 'Session de test', 'Description de test', NOW(), 1, 1, TRUE);

-- 8. Vérifier l'insertion
-- SELECT * FROM video_session WHERE session_id = 'test-session-123';

-- 9. Nettoyer la session de test
-- DELETE FROM video_session WHERE session_id = 'test-session-123'; 