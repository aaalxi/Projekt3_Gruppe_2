-- TEST ENVIRONMENT: ALL SCHEMAS AND TABLES WILL BE DROPPED WHEN RUN. --
-- RUN THIS FILE TO CREATE DATABASE AND TABLES  --
DROP DATABASE IF EXISTS projekt3_gruppe_2_db;
CREATE DATABASE Projekt3_Gruppe_2_db;

        USE Projekt3_Gruppe_2_db;
                                -- DO NOT AUTO FORMAT THIS, I'VE USED TIME FORMATTING ;'D --
-- JUST DROPPING TO SHOW THE SEQUENCE --
DROP TABLE IF EXISTS Damage;
DROP TABLE IF EXISTS ConditionReport;
DROP TABLE IF EXISTS User;
DROP TABLE IF EXISTS LeasingAgreement;
DROP TABLE IF EXISTS Prepurchase;
DROP TABLE IF EXISTS Customer;
DROP TABLE IF EXISTS Location;
DROP TABLE IF EXISTS StreetName;
DROP TABLE IF EXISTS Town;
DROP TABLE IF EXISTS TrimLevelEquipment;
DROP TABLE IF EXISTS Equipment;
DROP TABLE IF EXISTS TrimLevel;
DROP TABLE IF EXISTS CarModel;
DROP TABLE IF EXISTS Brand;


CREATE TABLE Brand
(
    brand_id             INT AUTO_INCREMENT PRIMARY KEY,             -- PK --
    brand_name           VARCHAR(255) NOT NULL
);

CREATE TABLE CarModel
(
    model_id             INT AUTO_INCREMENT PRIMARY KEY,             -- PK --
    brand_id             INT          NOT NULL,                      -- FK --
    model_name           VARCHAR(255) NOT NULL,

    -- REFERENTIAL INTEGRITY: --
    CONSTRAINT fk_carmodel_brand FOREIGN KEY (brand_id) REFERENCES Brand (brand_id)
);

CREATE TABLE TrimLevel
(
    trim_level_id        INT AUTO_INCREMENT PRIMARY KEY,             -- PK --
    model_id             INT          NOT NULL,                      -- FK --
    trim_level_name      VARCHAR(255) NOT NULL,

    -- FOREIGN KEY CONSTRAINTS:  --
    CONSTRAINT fk_trimlevel_carmodel FOREIGN KEY (model_id) REFERENCES CarModel (model_id)
);

CREATE TABLE Equipment
(
    equipment_id        INT AUTO_INCREMENT PRIMARY KEY,              -- PK --
    equipment_name      VARCHAR(255)  NOT NULL
);

-- COMBINATION TABLE/ HAS A. MAYBE THERE SHOULD BE ON DELETE CASCADE HERE --
CREATE TABLE TrimLevelEquipment
(
    trim_level_id       INT          NOT NULL,                       -- FK --
    equipment_id        INT          NOT NULl,                       -- FK --
    PRIMARY KEY (trim_level_id, equipment_id),
    FOREIGN KEY (trim_level_id) REFERENCES TrimLevel (trim_level_id),
    FOREIGN KEY (equipment_id) REFERENCES Equipment (equipment_id)
);

-- CHILD TABLE --
CREATE TABLE Car
(
    car_number          INT PRIMARY KEY,                             -- PK NOT AUTO INCREMENTED --
    trim_level_id       INT            NOT NULL,                     -- FK --
    frame_number        VARCHAR(255)   NOT NULL UNIQUE,              -- SK, REMOVED UNIQUE FROM HERE --
    steel_price         DECIMAL(7, 2)  NOT NULL,
    registration_fee    DECIMAL(7, 2)  NOT NULL,
    co2_emission        DECIMAL(5, 2)  NOT NULL,
    status              ENUM ('LEASEABLE', 'LEASED', 'MAINTENANCE', 'SELLABLE', 'SOLD') NOT NULL DEFAULT 'LEASEABLE',

    -- CONSTRAINTS: --
    CONSTRAINT fk_car_trimlevel FOREIGN KEY (trim_level_id) REFERENCES TrimLevel (trim_level_id),
    INDEX index_framenumber (frame_number)
);

-- PARENT TABLE --
CREATE TABLE Town
(
    town_id             INT AUTO_INCREMENT PRIMARY KEY,               -- PK --
    town_name           VARCHAR(255)   NOT NULL,
    postal_code         VARCHAR(255)
);

-- CHILD TABLE --
CREATE TABLE StreetName
(
    street_id           INT AUTO_INCREMENT PRIMARY KEY,               -- PK --
    town_id             INT             NOT NULL,                     -- FK --
    street_name         VARCHAR(255)    NOT NULL,

    CONSTRAINT fk_streetname_town FOREIGN KEY (town_id) REFERENCES Town (town_id)
);

-- CHILD TABLE --
CREATE TABLE Location
(
    location_id         INT AUTO_INCREMENT PRIMARY KEY,                -- PK --
    street_number       VARCHAR(255)     NOT NULL,
    isDS                BOOLEAN          NOT NULL,
    isFDM               BOOLEAN          NOT NULL,
    street_id           INT              NOT NULL,                     -- FK--

    CONSTRAINT fk_location_streetname FOREIGN KEY (street_id) REFERENCES StreetName (street_id)
    -- --
);

-- PARENT TABLE --
CREATE TABLE Customer
(
    customer_id         INT AUTO_INCREMENT PRIMARY KEY,               -- PK --
    name                VARCHAR(255)     NOT NULL,
    email               VARCHAR(255)     NOT NULL UNIQUE,
    phone_number        VARCHAR(255)     NOT NULL                    -- THIS ONE NEEDS TO BE REMOVED FOR WHITESPACE --
);

-- CHILD TABLE --
CREATE TABLE Prepurchase
(
    prepurchase_id           INT AUTO_INCREMENT PRIMARY KEY,          -- PK --
    maximum_kilometers       INT             NOT NULL,
    price                    DECIMAL (9,2)   NOT NULL,
    customer_id              INT             NOT NULL,                -- FK --
    car_number               INT             NOT NULL,                -- FK --

    CONSTRAINT fk_prepurchase_customer FOREIGN KEY (customer_id) REFERENCES Customer (customer_id),
    CONSTRAINT fk_prepurchase_car FOREIGN KEY (car_number) REFERENCES Car (car_number),
    -- COMPOSITE FK --
    CONSTRAINT uq_prepurchase_match UNIQUE (prepurchase_id, customer_id, car_number)
);

-- CHILD TABLE --
CREATE TABLE LeasingAgreement
(
    agreement_id            INT AUTO_INCREMENT PRIMARY KEY,            -- PK --
    car_number              INT NOT NULL,                              -- FK --
    customer_id             INT NOT NULL,                              -- FK --
    is_limited              BOOLEAN NOT NULL,
    is_closed               BOOLEAN NOT NULL DEFAULT FALSE,
    price                   DECIMAL(12,2) NOT NULL,
    maximum_kilometers      INT NOT NULL,
    start_date              DATE NOT NULL,
    end_date                DATE NOT NULL,
    prepurchase_id          INT NULL UNIQUE,             -- FK NULLABLE --
    pickup_location_id      INT NOT NULL,                              -- FK --
    dropoff_location_id     INT NULL,                                  -- FK NULLABLE --

    CONSTRAINT fk_leasing_car FOREIGN KEY (car_number) REFERENCES Car (car_number),
    CONSTRAINT fk_leasing_customer FOREIGN KEY (customer_id) REFERENCES Customer (customer_id),
    -- COMPOSITE FK --
    CONSTRAINT fk_leasing_prepurchase_match FOREIGN KEY (prepurchase_id, customer_id, car_number)
        REFERENCES Prepurchase(prepurchase_id, customer_id, car_number),
    CONSTRAINT fk_leasing_pickup FOREIGN KEY (pickup_location_id) REFERENCES Location (location_id),
    CONSTRAINT fk_leasing_dropoff FOREIGN KEY (dropoff_location_id) REFERENCES Location (location_id)
);

CREATE TABLE User
(
    user_id              INT AUTO_INCREMENT PRIMARY KEY,             -- PK --
    username             VARCHAR(50)  NOT NULL UNIQUE,
    password_hashed      VARCHAR(255) NOT NULL,
    role                 ENUM ('ADMIN', 'DATA_REGISTRATION','DAMAGE_AND_REPAIR', 'BUSINESS_DEVELOPER') NOT NULL
);

CREATE TABLE ConditionReport
(
    report_id           INT AUTO_INCREMENT PRIMARY KEY,
    kilometers_driven   INT NOT NULL,
    excess_kilometers   INT NOT NULL,
    car_number          INT NOT NULL,                                 -- FK --
    user_id             INT NOT NULL,                                 -- FK --

    CONSTRAINT fk_conditionreport_car FOREIGN KEY (car_number) REFERENCES Car(car_number),
    CONSTRAINT fk_conditionreport_user FOREIGN KEY (user_id) REFERENCES User (user_id)
);

CREATE TABLE Damage
(
    damage_id           INT AUTO_INCREMENT PRIMARY KEY,
    description         VARCHAR(255) NOT NULL,
    price               DECIMAL(8,2) NOT NULL,
    report_id           INT NOT NULL,                                  -- FK --

    CONSTRAINT fk_damage_conditionreport FOREIGN KEY (report_id) REFERENCES ConditionReport (report_id)
)
