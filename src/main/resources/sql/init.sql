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