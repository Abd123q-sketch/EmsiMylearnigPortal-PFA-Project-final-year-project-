-- Ajouter le groupe IIR16
INSERT INTO groupe (groupe, administration_id) VALUES ('IIR16', 1);

-- Ajouter des enseignants supplémentaires pour IIR16
INSERT INTO enseignant (nom, prenom, tel, profession, email, password, role, administration_id) VALUES
('Dupont', 'Pierre', 0611111111, 'Professeur', 'pierre.dupont@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ENSEIGNANT', 1),
('Martin', 'Sophie', 0622222222, 'Professeur', 'sophie.martin@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ENSEIGNANT', 1),
('Bernard', 'Marie', 0633333333, 'Professeur', 'marie.bernard@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ENSEIGNANT', 1);

-- Ajouter des étudiants au groupe IIR16
INSERT INTO etudiant (nom, prenom, matricule, email, password, role, telephone, groupe_id) VALUES
('Dubois', 'Thomas', 'E006', 'thomas.dubois@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0666666666, 6),
('Leroy', 'Emma', 'E007', 'emma.leroy@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0677777777, 6),
('Moreau', 'Lucas', 'E008', 'lucas.moreau@email.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'ETUDIANT', 0688888888, 6);

-- Associer les enseignants au groupe IIR16 (groupe_id = 6)
INSERT INTO groupe_enseignant (groupe_id, enseignant_id) VALUES
(6, 4), -- Pierre Dupont teaches IIR16
(6, 5), -- Sophie Martin teaches IIR16
(6, 6); -- Marie Bernard teaches IIR16 