-- Migration pour créer la table Message
CREATE TABLE IF NOT EXISTS message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_type VARCHAR(50) NOT NULL,
    sender_id BIGINT NOT NULL,
    receiver_type VARCHAR(50) NOT NULL,
    receiver_id BIGINT NOT NULL,
    subject VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    timestamp DATETIME NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_by_sender BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_by_receiver BOOLEAN NOT NULL DEFAULT FALSE
);

-- Index pour améliorer les performances
CREATE INDEX idx_message_sender ON message(sender_type, sender_id);
CREATE INDEX idx_message_receiver ON message(receiver_type, receiver_id);
CREATE INDEX idx_message_timestamp ON message(timestamp);
CREATE INDEX idx_message_deleted_sender ON message(sender_type, sender_id, deleted_by_sender);
CREATE INDEX idx_message_deleted_receiver ON message(receiver_type, receiver_id, deleted_by_receiver); 