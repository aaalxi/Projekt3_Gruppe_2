-- ALL CREATE QUERIES GOES IN THIS FILE  --

CREATE DATABASE IF NOT EXISTS projekt3_gruppe_2_db;

USE projekt3_gruppe_2_db;
DROP TABLE IF EXISTS User;


CREATE TABLE User(
              user_id INT PRIMARY KEY AUTO_INCREMENT,
              user_name INT UNIQUE,
              password_hashed VARCHAR(255) NOT NULL,
              role ENUM('ADMIN', 'DATA_REGISTRATION','DAMAGE_AND_REPAIR', 'BUSINESS_DEVELOPER') NOT NULL
       )


