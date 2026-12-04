-- ---------------------------------------------------------------------
-- Testdata: én bruger af hver rolle (til at logge ind under udvikling)
-- ---------------------------------------------------------------------
INSERT INTO users (name, email, phone_number, address, password, role) VALUES
('Julie Test', 'julie@test.dk',  '12345678', 'Firskovvej 18', 'julietest123', 'customer'),
('Admin Fog',  'admin@fog.dk',   '87654321', 'Firskovvej 20', 'admin1234',    'admin'),
('Seller Fog', 'seller@fog.dk',  '11223344', 'Firskovvej 20', 'seller1234',   'seller');