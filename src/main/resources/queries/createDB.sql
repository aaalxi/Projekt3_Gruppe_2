-- ALL CREATE QUERIES GOES IN THIS FILE  --
DROP DATABASE IF EXISTS projekt3_gruppe_2_db;
CREATE DATABASE IF NOT EXISTS Projekt3_Gruppe_2_db;

USE Projekt3_Gruppe_2_db;
DROP TABLE IF EXISTS User;
DROP TABLE IF EXISTS Brand;
DROP TABLE IF EXISTS CarModel;
DROP TABLE IF EXISTS TrimLevel;
DROP TABLE IF EXISTS Equipment;
DROP TABLE IF EXISTS TrimLevelEquipment;
DROP TABLE IF EXISTS Car;

CREATE TABLE User(
              user_id INT PRIMARY KEY AUTO_INCREMENT,
              user_name VARCHAR(50) UNIQUE,
              password_hashed VARCHAR(255) NOT NULL,
              role ENUM('ADMIN', 'DATA_REGISTRATION','DAMAGE_AND_REPAIR', 'BUSINESS_DEVELOPER') NOT NULL
       );

CREATE TABLE Brand (
                       brand_id INT AUTO_INCREMENT,
                       brand_name VARCHAR(60) NOT NULL,
                       PRIMARY KEY (brand_id)               -- NO NOT NULL IN FRONT OF PRIMARY KEY--
);

CREATE TABLE CarModel (
                          model_id INT AUTO_INCREMENT,          -- PK --
                          brand_id INT NOT NULL,                -- FK --
                          model_name VARCHAR(60) NOT NULL,
                          PRIMARY KEY (model_id),
                          FOREIGN KEY (brand_id) REFERENCES Brand (brand_id)
);

CREATE TABLE TrimLevel (
                           trim_level_id INT AUTO_INCREMENT,     -- PK --
                           model_id INT NOT NULL,                -- FK --
                           trim_level_name VARCHAR(45) NOT NULL,
                           PRIMARY KEY (trim_level_id),
                           FOREIGN KEY (model_id) REFERENCES CarModel (model_id)
);

CREATE TABLE Equipment (
                           equipment_id INT AUTO_INCREMENT,     -- PK --
                           equipment_name VARCHAR(45) NOT NULL,
                           PRIMARY KEY (equipment_id)
);

CREATE TABLE TrimLevelEquipment (
                                    trim_level_id INT NOT NULL,
                                    equipment_id INT NOT NULl,
                                    PRIMARY KEY (trim_level_id, equipment_id),
                                    FOREIGN KEY (trim_level_id) REFERENCES TrimLevel (trim_level_id),
                                    FOREIGN KEY (equipment_id) REFERENCES Equipment (equipment_id)
);

CREATE TABLE Car (
                     car_number INT,                             -- PK: NOTICE: NOT AUTO INCREMENTED --
                     trim_level_id INT NOT NULL,                 -- FK --
                     frame_number VARCHAR (45) UNIQUE NOT NULL,
                     steel_price DECIMAL (7,2) NOT NULL,
                     registration_fee DECIMAL (7,2) NOT NULL,
                     co2_emission DECIMAL (5,2) NOT NULL,
                     status ENUM ('LEASEABLE', 'LEASED', 'MAINTENANCE', 'SELLABLE', 'SOLD') NOT NULL DEFAULT 'LEASEABLE',
                     PRIMARY KEY (car_number),
                     FOREIGN KEY (trim_level_id) REFERENCES TrimLevel (trim_level_id),
                     INDEX index_frame_number (frame_number)        -- SECONDARY KEY --

);



