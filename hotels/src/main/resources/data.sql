INSERT INTO hotels (nom, ville, adresse, etoiles) VALUES
('Hotel Carthage', 'Tunis', 'Avenue Habib Bourguiba, Tunis', 5),
('Hotel Sidi Bou', 'Sidi Bou Said', 'Rue Taieb Mhiri, Sidi Bou Said', 4),
('Hotel Medina', 'Sousse', 'Boulevard de la Corniche, Sousse', 4);

INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '101', 'SIMPLE', 120.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Carthage';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '102', 'DOUBLE', 180.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Carthage';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '201', 'DOUBLE', 200.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Carthage';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '202', 'SUITE', 350.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Carthage';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '301', 'SUITE', 420.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Carthage';

INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '101', 'SIMPLE', 140.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Sidi Bou';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '102', 'DOUBLE', 210.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Sidi Bou';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '201', 'DOUBLE', 230.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Sidi Bou';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '202', 'SUITE', 390.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Sidi Bou';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '301', 'SUITE', 450.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Sidi Bou';

INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '101', 'SIMPLE', 100.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Medina';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '102', 'DOUBLE', 160.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Medina';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '201', 'DOUBLE', 190.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Medina';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '202', 'SUITE', 320.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Medina';
INSERT INTO chambres (hotel_id, numero, type, prix_par_nuit, disponible, version)
SELECT id, '301', 'SUITE', 380.00, TRUE, 0 FROM hotels WHERE nom = 'Hotel Medina';
