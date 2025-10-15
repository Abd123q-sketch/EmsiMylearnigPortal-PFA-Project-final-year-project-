-- Fix video_session table: rename is_open to is_active to match entity
ALTER TABLE video_session CHANGE COLUMN is_open is_active BOOLEAN NOT NULL DEFAULT TRUE; 