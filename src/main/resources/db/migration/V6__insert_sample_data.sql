-- Insert sample data into groupe table
INSERT INTO groupe (groupe, administration_id) VALUES
('IIR10', 1),
('IIR11', 1),
('IIR12', 1),
('IIR13', 1),
('IIR14', 1);

-- Insert sample data into enseignant table
INSERT INTO enseignant (nom, prenom, tel, profession, email, password, role, administration_id) VALUES
('Smith', 'John', 0612345678, 'Professeur', 'john.smith@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ENSEIGNANT', 1),
('Johnson', 'Mary', 0623456789, 'Professeur', 'mary.johnson@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ENSEIGNANT', 1),
('Williams', 'James', 0634567890, 'Professeur', 'james.williams@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ENSEIGNANT', 1);

-- Insert sample data into etudiant table
INSERT INTO etudiant (nom, prenom, matricule, email, password, role, telephone, groupe_id) VALUES
('Doe', 'John', 'E001', 'john.doe@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0612345678, 1),
('Smith', 'Jane', 'E002', 'jane.smith@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0623456789, 1),
('Johnson', 'Bob', 'E003', 'bob.johnson@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0634567890, 2),
('Williams', 'Alice', 'E004', 'alice.williams@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0645678901, 2),
('Brown', 'Charlie', 'E005', 'charlie.brown@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0656789012, 3);

-- Insert sample data into groupe_enseignant junction table
INSERT INTO groupe_enseignant (groupe_id, enseignant_id) VALUES
(1, 1), -- John Smith teaches IIR10
(2, 1), -- John Smith also teaches IIR11
(1, 2), -- Mary Johnson teaches IIR10
(3, 2), -- Mary Johnson also teaches IIR12
(2, 3), -- James Williams teaches IIR11
(3, 3); -- James Williams also teaches IIR12 