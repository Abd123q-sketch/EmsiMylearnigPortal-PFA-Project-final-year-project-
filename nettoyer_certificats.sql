-- Script SQL pour nettoyer les espaces en trop dans les certificats
-- À exécuter directement dans votre base de données

-- Nettoyer les espaces en trop dans le nom de l'étudiant
UPDATE certificat 
SET nom_etudiant = TRIM(REGEXP_REPLACE(nom_etudiant, '\\s+', ' '))
WHERE nom_etudiant != TRIM(REGEXP_REPLACE(nom_etudiant, '\\s+', ' '));

-- Nettoyer les espaces en trop dans le nom de l'enseignant
UPDATE certificat 
SET nom_enseignant = TRIM(REGEXP_REPLACE(nom_enseignant, '\\s+', ' '))
WHERE nom_enseignant != TRIM(REGEXP_REPLACE(nom_enseignant, '\\s+', ' '));

-- Nettoyer les espaces en trop dans le nom du cours
UPDATE certificat 
SET nom_cours = TRIM(nom_cours)
WHERE nom_cours != TRIM(nom_cours);

-- Afficher le nombre de certificats mis à jour
SELECT 
    'Certificats mis à jour' as operation,
    COUNT(*) as nombre
FROM certificat 
WHERE nom_etudiant != TRIM(REGEXP_REPLACE(nom_etudiant, '\\s+', ' '))
   OR nom_enseignant != TRIM(REGEXP_REPLACE(nom_enseignant, '\\s+', ' '))
   OR nom_cours != TRIM(nom_cours);

-- Afficher quelques exemples de certificats après nettoyage
SELECT 
    id,
    nom_etudiant,
    nom_enseignant,
    nom_cours
FROM certificat 
LIMIT 10; 