-- Create groupe table
CREATE TABLE IF NOT EXISTS groupe (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    groupe VARCHAR(255) NOT NULL,
    administration_id BIGINT,
    FOREIGN KEY (administration_id) REFERENCES administration(id)
);

-- Create enseignant table
CREATE TABLE IF NOT EXISTS enseignant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    tel INT,
    profession VARCHAR(255),
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    administration_id BIGINT,
    FOREIGN KEY (administration_id) REFERENCES administration(id)
);

-- Create etudiant table
CREATE TABLE IF NOT EXISTS etudiant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    prenom VARCHAR(255) NOT NULL,
    matricule VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    telephone INT,
    groupe_id BIGINT,
    FOREIGN KEY (groupe_id) REFERENCES groupe(id)
);

-- Create groupe_enseignant junction table for many-to-many relationship
CREATE TABLE IF NOT EXISTS groupe_enseignant (
    groupe_id BIGINT,
    enseignant_id BIGINT,
    PRIMARY KEY (groupe_id, enseignant_id),
    FOREIGN KEY (groupe_id) REFERENCES groupe(id),
    FOREIGN KEY (enseignant_id) REFERENCES enseignant(id)
); 