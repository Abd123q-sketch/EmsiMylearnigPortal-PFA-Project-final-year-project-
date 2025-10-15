-- Simple SQL script to delete all courses except "programmation java"
-- Run this in your MySQL database

-- Delete all courses except the one with title "programmation java"
DELETE FROM cours WHERE titre != 'programmation java'; 