-- =====================================================================
-- Fog Carport – database schema (PostgreSQL)
-- WARNING: the DROP statements delete these tables AND their data.
-- =====================================================================

DROP TABLE IF EXISTS parts_list_line, orders, material, carport, users CASCADE;


-- ---------------------------------------------------------------------
-- users: customers, sellers and admins in one table (role column)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id     SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    phone_number       VARCHAR(20),
    address     VARCHAR(200),
    password    VARCHAR(60)  NOT NULL, -- bCrypt
    role        VARCHAR(20)  NOT NULL DEFAULT 'customer'
    CHECK (role IN ('customer', 'seller', 'admin'))
);


-- ---------------------------------------------------------------------
-- carport: the measurements the customer orders (in cm)
-- ---------------------------------------------------------------------
CREATE TABLE carport (
    carport_id  SERIAL PRIMARY KEY,
    length      INTEGER NOT NULL CHECK (length > 0),
    width       INTEGER NOT NULL CHECK (width > 0),
    height      INTEGER NOT NULL CHECK (height > 0)
);


-- ---------------------------------------------------------------------
-- orders: one order = one carport. Seller is assigned per order.
-- seller_id NULL = ledig ordre (no seller has taken it yet)
-- cost_price  = kostpris (sum af styklisten på det tidspunkt ordren blev beregnet)
-- sales_price = salgsprisen sælgeren sender som tilbud
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    order_id    SERIAL PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES users (user_id),
    seller_id   INTEGER REFERENCES users (user_id),
    carport_id  INTEGER NOT NULL UNIQUE REFERENCES carport (carport_id),
    status      VARCHAR(20) NOT NULL DEFAULT 'NEW'
        CHECK (status IN ('NEW', 'PROCESSING', 'PENDING', 'CANCELLED', 'ACCEPTED', 'COMPLETED')),
    cost_price  NUMERIC(10, 2) CHECK (cost_price >= 0),
    sales_price NUMERIC(10, 2) CHECK (sales_price >= 0),
    is_paid     BOOLEAN NOT NULL DEFAULT FALSE,
    seller_note TEXT,
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);


-- ---------------------------------------------------------------------
-- material: all materials in one table, kind given by type
-- ---------------------------------------------------------------------
CREATE TABLE material (
    material_id SERIAL PRIMARY KEY,
    type        VARCHAR(30) NOT NULL
    CHECK (type IN ('post', 'fascia_board', 'beam', 'rafter', 'roof_panel')),
    description VARCHAR(100) NOT NULL,
    price       NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    unit        VARCHAR(10) NOT NULL DEFAULT 'stk',
    length      INTEGER,
    width       INTEGER,
    height      INTEGER
);


-- ---------------------------------------------------------------------
-- parts_list_line: the stykliste. All rows with the same carport_id
-- form one parts list (no separate parts_list table needed)
-- unit_price + unit er et "snapshot" af materialet, da linjen blev lavet.
-- Derfor ændres eksisterende styklister ikke, når admin ændrer en pris (US-14 AC-4).
-- ---------------------------------------------------------------------
CREATE TABLE parts_list_line (
    parts_list_line_id SERIAL PRIMARY KEY,
    carport_id         INTEGER NOT NULL REFERENCES carport (carport_id) ON DELETE CASCADE,
    material_id        INTEGER NOT NULL REFERENCES material (material_id),
    quantity           INTEGER NOT NULL CHECK (quantity > 0),
    unit_price         NUMERIC(10, 2) NOT NULL CHECK (unit_price > 0),
    unit               VARCHAR(10) NOT NULL,
    description        VARCHAR(200)
);





-- Testdata: én bruger af hver rolle (til at logge ind under udvikling)
-- ---------------------------------------------------------------------
INSERT INTO users (name, email, phone_number, address, password, role) VALUES
   ('julie test', 'julie@test.dk',  '12345678', 'Firskovvej 18', '$2a$10$xQxmwUgEWoaU7LK6T5imSe7YHkOQZcp2MWEpODi5aQVi3sfZcsMd.', 'customer'),
   ('admin fog',  'admin@fog.dk',   '87654321', 'Firskovvej 20', '$2a$10$N5zzoSYrbbp4SU5eGQ6ejeS7LU43RP47r5DVbymXWBYAqUcpqbVf6',    'admin'),
   ('seller fog', 'seller@fog.dk',  '11223344', 'Firskovvej 20', '$2a$10$SggiOKOHxo0tg.gyRtnJpOBAT69aMttLAhiS/y2tc2PulPclsLwn6',   'seller'),
   ('sellerB fog', 'sellerb@fog.dk', '55667788', 'Firskovvej 20', '$2a$10$vCOom31LnOLSjvAZBCd5vOTdeY6UiEkKcU3P1q.Y4j59GcJht7EYC', 'seller');


-- Test data for Materials
INSERT INTO material (type, description, price, length, width, height)
SELECT *
FROM (VALUES
          -- Stolper (posts) – 97x97 mm fuldkantet fyr, trykimp. NTR/A
          ('post',         'Stolpe, 97 × 97 mm trykimp.',               137.85, 300,  97,  97),
          ('post',         'Stolpe, 97 × 97 mm trykimp.',               165.41, 360,  97,  97),

          -- Remme (beams) – 47x200 spærtræ C24, høvlet til 45x195
          ('beam',         'Rem, 45 × 195 mm spærtræ C24 høvlet',       179.82, 360,  45, 195),
          ('beam',         'Rem, 45 × 195 mm spærtræ C24 høvlet',       254.15, 480,  45, 195),
          ('beam',         'Rem, 45 × 195 mm spærtræ C24 høvlet',       479.70, 600,  45, 195),
          ('beam',         'Rem, 45 × 195 mm spærtræ C24 høvlet',       575.64, 720,  45, 195),

          -- Spær (rafters) – same product as remme
          ('rafter',       'Spær, 45 × 195 mm spærtræ C24 høvlet',      179.82, 360,  45, 195),
          ('rafter',       'Spær, 45 × 195 mm spærtræ C24 høvlet',      254.15, 480,  45, 195),
          ('rafter',       'Spær, 45 × 195 mm spærtræ C24 høvlet',      479.70, 600,  45, 195),

          -- Sternbrædder (fascia boards) – VTA trykimp. NTR/AB
          ('fascia_board', 'Understernbrædt, 25 × 200 mm trykimp.',     176.22, 360,  25, 200),
          ('fascia_board', 'Understernbrædt, 25 × 200 mm trykimp.',     264.33, 540,  25, 200),
          ('fascia_board', 'Oversternbrædt, 25 × 125 mm trykimp.',      125.82, 360,  25, 125),
          ('fascia_board', 'Oversternbrædt, 25 × 125 mm trykimp.',      188.73, 540,  25, 125),

          -- Tagplader (roof panels) – Plastmo Ecolite trapez 70/16 klar, 109 cm bred
          ('roof_panel',   'Tagplade, trapez 70/16 klar',               239.00, 240, NULL, NULL),
          ('roof_panel',   'Tagplade, trapez 70/16 klar',               289.00, 300, NULL, NULL),
          ('roof_panel',   'Tagplade, trapez 70/16 klar',               349.00, 360, NULL, NULL),
          ('roof_panel',   'Tagplade, trapez 70/16 klar',               399.00, 420, NULL, NULL),
          ('roof_panel',   'Tagplade, trapez 70/16 klar',               449.00, 480, NULL, NULL)
     ) AS v (type, description, price, length, width, height)
WHERE NOT EXISTS (SELECT 1 FROM material);

-- Check the result:
SELECT material_id, type, description, length, price
FROM material
ORDER BY type, length;