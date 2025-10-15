-- SQL script to delete all courses except the one with title "programmation java"
-- This script handles foreign key constraints and related data

-- First, let's see what courses exist
SELECT id, titre, description FROM cours;

-- Delete related data from junction tables first (to avoid foreign key constraint violations)
-- Delete from cours_etudiants junction table
DELETE FROM cours_etudiants 
WHERE cours_id IN (
    SELECT id FROM cours 
    WHERE titre != 'programmation java'
);

-- Delete from cours_groupes junction table  
DELETE FROM cours_groupes 
WHERE cours_id IN (
    SELECT id FROM cours 
    WHERE titre != 'programmation java'
);

-- Delete related modules for courses to be deleted
DELETE FROM module 
WHERE cours_id IN (
    SELECT id FROM cours 
    WHERE titre != 'programmation java'
);

-- Delete related inscriptions for courses to be deleted
DELETE FROM inscription_cours 
WHERE cours_id IN (
    SELECT id FROM cours 
    WHERE titre != 'programmation java'
);

-- Delete related video sessions for courses to be deleted
DELETE FROM video_session 
WHERE cours_id IN (
    SELECT id FROM cours 
    WHERE titre != 'programmation java'
);

-- Delete related evaluation_finale for courses to be deleted
DELETE FROM evaluation_finale 
WHERE id IN (
    SELECT evaluation_finale_id FROM cours 
    WHERE titre != 'programmation java' AND evaluation_finale_id IS NOT NULL
);

-- Finally, delete the courses themselves (except "programmation java")
DELETE FROM cours 
WHERE titre != 'programmation java';

-- Verify the result
SELECT id, titre, description FROM cours; 