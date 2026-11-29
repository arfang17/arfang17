-- V1 : socle initial — utilisateurs, catégories d'équipement, équipements.
-- Les publications, paiements, disponibilités, visites, etc. arriveront dans des migrations suivantes.

CREATE TABLE users (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name        VARCHAR(100),
    last_name         VARCHAR(100),
    company_name      VARCHAR(200),
    phone             VARCHAR(20)  NOT NULL,
    email             VARCHAR(255),
    password_hash     VARCHAR(255) NOT NULL,
    account_type      VARCHAR(20)  NOT NULL,
    role              VARCHAR(20)  NOT NULL DEFAULT 'USER',
    status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    phone_verified    BOOLEAN      NOT NULL DEFAULT FALSE,
    terms_accepted_at TIMESTAMPTZ  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_users_phone UNIQUE (phone),
    CONSTRAINT ck_users_account_type CHECK (account_type IN ('INDIVIDUAL', 'COMPANY')),
    CONSTRAINT ck_users_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE', 'SUSPENDED', 'DELETED')),
    CONSTRAINT ck_users_identity CHECK (
        (account_type = 'INDIVIDUAL' AND first_name IS NOT NULL AND last_name IS NOT NULL)
        OR (account_type = 'COMPANY' AND company_name IS NOT NULL)
    )
);

-- E-mail facultatif mais unique (insensible à la casse) lorsqu'il est renseigné.
CREATE UNIQUE INDEX uk_users_email_lower ON users (lower(email)) WHERE email IS NOT NULL;

CREATE TABLE equipment_categories (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_equipment_categories_name UNIQUE (name),
    CONSTRAINT ck_equipment_categories_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);

-- RG01 : une ligne = un équipement physique (jamais de quantité).
CREATE TABLE equipments (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id        BIGINT        NOT NULL REFERENCES users (id),
    category_id     BIGINT        NOT NULL REFERENCES equipment_categories (id),
    name            VARCHAR(150)  NOT NULL,
    description     TEXT,
    brand           VARCHAR(100),
    model           VARCHAR(100),
    technical_specs TEXT,
    condition       VARCHAR(20)   NOT NULL,
    known_defects   TEXT,
    owner_notes     TEXT,
    rental_price    NUMERIC(12, 2) NOT NULL,
    price_unit      VARCHAR(10)   NOT NULL,
    currency        VARCHAR(3)    NOT NULL DEFAULT 'XOF',
    region          VARCHAR(100)  NOT NULL,
    commune         VARCHAR(100)  NOT NULL,
    neighborhood    VARCHAR(100),
    latitude        NUMERIC(9, 6),
    longitude       NUMERIC(9, 6),
    status          VARCHAR(20)   NOT NULL DEFAULT 'ENABLED',
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_equipments_condition CHECK (condition IN ('NEW', 'EXCELLENT', 'GOOD', 'FAIR', 'POOR')),
    CONSTRAINT ck_equipments_price CHECK (rental_price >= 0),
    CONSTRAINT ck_equipments_price_unit CHECK (price_unit IN ('HOUR', 'DAY', 'WEEK', 'MONTH')),
    CONSTRAINT ck_equipments_status CHECK (status IN ('ENABLED', 'DISABLED')),
    CONSTRAINT ck_equipments_lat CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),
    CONSTRAINT ck_equipments_lng CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180)
);

CREATE INDEX ix_equipments_owner ON equipments (owner_id);
CREATE INDEX ix_equipments_category ON equipments (category_id);
CREATE INDEX ix_equipments_location ON equipments (region, commune);

-- Catégories de départ (cahier des charges, §1.1).
INSERT INTO equipment_categories (name, description) VALUES
    ('Bétonnières', 'Bétonnières et malaxeurs'),
    ('Compacteurs', 'Plaques vibrantes, pilonneuses, rouleaux'),
    ('Groupes électrogènes', 'Production d''énergie sur chantier'),
    ('Grues', 'Grues mobiles et grues à tour'),
    ('Excavatrices', 'Pelles hydrauliques et mini-pelles'),
    ('Échafaudages', 'Échafaudages et étaiements'),
    ('Camions', 'Camions bennes, toupies, plateaux'),
    ('Engins de terrassement', 'Chargeuses, bulldozers, niveleuses');
