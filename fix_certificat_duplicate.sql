-- Script SQL pour résoudre le problème de contrainte d'unicité sur les certificats
-- À exécuter directement dans votre base de données

-- 1. Identifier les certificats en double
SELECT 
    etudiant_id,
    cours_id,
    COUNT(*) as nombre_certificats,
    GROUP_CONCAT(id ORDER BY date_generation DESC) as ids_certificats
FROM certificat 
GROUP BY etudiant_id, cours_id 
HAVING COUNT(*) > 1;

-- 2. Supprimer les certificats en double (garder le plus récent)
DELETE c1 FROM certificat c1
INNER JOIN certificat c2 
WHERE c1.etudiant_id = c2.etudiant_id 
  AND c1.cours_id = c2.cours_id 
  AND c1.id < c2.id;

-- 3. Vérifier qu'il n'y a plus de doublons
SELECT 
    etudiant_id,
    cours_id,
    COUNT(*) as nombre_certificats
FROM certificat 
GROUP BY etudiant_id, cours_id 
HAVING COUNT(*) > 1;

-- 4. Supprimer la contrainte d'unicité problématique (si elle existe)
-- Note: Cette commande peut varier selon votre version de MySQL
-- Si vous obtenez une erreur, la contrainte n'existe peut-être pas

-- Option 1: Supprimer par nom de contrainte
-- ALTER TABLE certificat DROP INDEX UKbm5m152wpd9kcogarg2elasvd;

-- Option 2: Supprimer par nom de contrainte (si différent)
-- ALTER TABLE certificat DROP INDEX certificat_etudiant_cours_unique;

-- Option 3: Lister toutes les contraintes pour identifier la bonne
SHOW INDEX FROM certificat;

-- 5. Créer une nouvelle contrainte d'unicité plus robuste (optionnel)
-- ALTER TABLE certificat ADD CONSTRAINT certificat_etudiant_cours_unique UNIQUE (etudiant_id, cours_id);

-- 6. Vérifier la structure finale de la table
DESCRIBE certificat;

-- 7. Afficher quelques certificats pour vérification
SELECT 
    id,
    etudiant_id,
    cours_id,
    nom_etudiant,
    nom_cours,
    date_generation
FROM certificat 
ORDER BY date_generation DESC 
LIMIT 10; 