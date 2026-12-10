-- ---------------------------------------------------------------------
-- Testdata: én bruger af hver rolle (til at logge ind under udvikling)
-- ---------------------------------------------------------------------
INSERT INTO users (name, email, phone_number, address, password, role) VALUES
('julie test', 'julie@test.dk',  '12345678', 'Firskovvej 18', 'julietest123', 'customer'),
('admin fog',  'admin@fog.dk',   '87654321', 'Firskovvej 20', 'admin1234',    'admin'),
('seller fog', 'seller@fog.dk',  '11223344', 'Firskovvej 20', 'seller1234',   'seller'),
('sellerB fog', 'sellerb@fog.dk', '55667788', 'Firskovvej 20', 'sellerb4321', 'seller');
