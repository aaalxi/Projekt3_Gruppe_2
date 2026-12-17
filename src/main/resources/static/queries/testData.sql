-- RUN THIS FILE AFTER 'createDB.sql' TO CREATE TEST DATA --

USE projekt3_gruppe_2_db;
-- PASSWORD FOR ALL: demo
INSERT INTO User(username, password_hashed, role)
VALUES
    ( 'demo', '$2a$10$xWZLPFi6duyATXwpJaTY/OdrFjsjOa8pFgSiVLocYFvmGKzCFvTZe', 'ADMIN'),
    ( 'Benjamin', '$2a$10$xWZLPFi6duyATXwpJaTY/OdrFjsjOa8pFgSiVLocYFvmGKzCFvTZe', 'DATA_REGISTRATION'),
    ('Niels','$2a$10$xWZLPFi6duyATXwpJaTY/OdrFjsjOa8pFgSiVLocYFvmGKzCFvTZe', 'DAMAGE_AND_REPAIR'),
    ( 'Jannick', '$2a$10$xWZLPFi6duyATXwpJaTY/OdrFjsjOa8pFgSiVLocYFvmGKzCFvTZe', 'BUSINESS_DEVELOPER');


-- BRANDS
INSERT INTO Brand (brand_id, brand_name)
VALUES (1, 'Volkswagen'),
       (2, 'BMW'),
       (3, 'Toyota'),
       (4, 'Tesla'),
       (5, 'Audi');

-- CAR MODELS
INSERT INTO CarModel (model_id, brand_id, model_name)
VALUES (1, 1, 'Golf'),
       (2, 1, 'ID.4'),
       (3, 2, '3 Series'),
       (4, 3, 'Corolla'),
       (5, 4, 'Model 3'),
       (6, 5, 'A4'),
       (7, 1, 'Tiguan'),
       (8, 2, 'X5'),
       (9, 3, 'RAV4'),
       (10, 4, 'Model Y'),
       (11, 5, 'Q5');

-- TRIM LEVELS
INSERT INTO TrimLevel (trim_level_id, model_id, trim_level_name)
VALUES (1, 1, 'Life'),
       (2, 1, 'R-Line'),
       (3, 2, 'Pro'),
       (4, 3, 'M Sport'),
       (5, 4, 'Active'),
       (6, 5, 'Long Range'),
       (7, 6, 'S-Line'),
       (8, 7, 'Elegance'),
       (9, 8, 'xDrive40i'),
       (10, 9, 'Hybrid'),
       (11, 10, 'Long Range'),
       (12, 11, 'S-Line'),
       (13, 1, 'Style'),
       (14, 3, 'Luxury Line');

-- EQUIPMENT
INSERT INTO Equipment (equipment_id, equipment_name)
VALUES (1, 'Automatic transmission'),
       (2, 'Adaptive cruise control'),
       (3, 'Heated seats'),
       (4, 'Parking sensors'),
       (5, 'Rear view camera'),
       (6, 'Navigation system'),
       (7, 'LED headlights'),
       (8, 'Panoramic sunroof'),
       (9, 'Lane assist'),
       (10, 'Apple CarPlay');

-- TRIM LEVEL EQUIPMENT
INSERT INTO TrimLevelEquipment (trim_level_id, equipment_id)
VALUES
-- Volkswagen Golf Life
(1, 1),
(1, 2),
(1, 4),
(1, 7),
(1, 9),

-- Volkswagen Golf R-Line
(2, 1),
(2, 2),
(2, 3),
(2, 4),
(2, 5),
(2, 6),
(2, 7),
(2, 9),
(2, 10),

-- Volkswagen ID.4 Pro
(3, 1),
(3, 2),
(3, 3),
(3, 4),
(3, 5),
(3, 6),
(3, 7),
(3, 8),
(3, 9),

-- BMW 3 Series M Sport
(4, 1),
(4, 2),
(4, 3),
(4, 5),
(4, 6),
(4, 7),
(4, 8),
(4, 9),
(4, 10),

-- Toyota Corolla Active
(5, 1),
(5, 2),
(5, 4),
(5, 5),
(5, 7),
(5, 9),
(5, 10),

-- Tesla Model 3 Long Range
(6, 1),
(6, 2),
(6, 3),
(6, 5),
(6, 6),
(6, 8),
(6, 9),

-- Audi A4 S-Line
(7, 1),
(7, 2),
(7, 3),
(7, 4),
(7, 5),
(7, 6),
(7, 7),
(7, 9),
(7, 10),

-- Additional trim level equipment
(8, 1),
(8, 2),
(8, 4),
(8, 5),
(8, 6),
(8, 7),
(8, 9),
(9, 1),
(9, 2),
(9, 3),
(9, 4),
(9, 5),
(9, 6),
(9, 7),
(9, 8),
(9, 9),
(10, 1),
(10, 2),
(10, 4),
(10, 5),
(10, 6),
(10, 7),
(10, 9),
(10, 10),
(11, 1),
(11, 2),
(11, 3),
(11, 5),
(11, 6),
(11, 8),
(11, 9),
(11, 10),
(12, 1),
(12, 2),
(12, 3),
(12, 4),
(12, 5),
(12, 6),
(12, 7),
(12, 9),
(12, 10),
(13, 1),
(13, 2),
(13, 3),
(13, 4),
(13, 5),
(13, 6),
(13, 7),
(13, 9),
(14, 1),
(14, 2),
(14, 3),
(14, 4),
(14, 5),
(14, 6),
(14, 7),
(14, 8),
(14, 9),
(14, 10);


-- CARS
INSERT INTO Car (car_number,trim_level_id,frame_number,steel_price,registration_fee,co2_emission,status)
VALUES

-- LEASEABLE
(1001, 1, 'WVWZZZ1KZ6W100001', 18000.00, 25000.00, 125.00, 'LEASEABLE'),
(1002, 2, 'WVWZZZ1KZ6W100002', 21000.00, 28000.00, 132.00, 'LEASEABLE'),
(1003, 3, 'WVWZZZ1KZ6W100003', 26000.00, 32000.00, 0.00, 'LEASEABLE'),

-- LEASED
(1004, 4, 'WBA8E91010K100004', 32000.00, 35000.00, 145.00, 'LEASED'),
(1005, 5, 'JTDBR32E20J100005', 19000.00, 22000.00, 110.00, 'LEASED'),
(1013, 2, 'WAUAAA8K9DA100013', 22000.00, 12000, 85, 'LEASED'),

-- MAINTENANCE
(1006, 6, '5YJ3E1EA7KF100006', 34000.00, 0.00, 0.00, 'MAINTENANCE'),

-- SELLABLE
(1007, 7, 'WAUZZZ8K9DA100007', 25000.00, 33000.00, 138.00, 'SELLABLE'),

-- SOLD
(1008, 1, 'WVWZZZ1KZ6W100008', 17000.00, 24000.00, 125.00, 'SOLD'),

-- MORE TEST CARS
(1009, 2, 'WVWZZZ1KZ6W100009', 22000.00, 28000.00, 132.00, 'LEASEABLE'),
(1010, 3, 'WVWZZZ1KZ6W100010', 25000.00, 32000.00, 0.00, 'LEASEABLE'),
(1011, 4, 'WBA8E91010K100011', 35000.00, 35000.00, 145.00, 'LEASEABLE'),
(1012, 6, '5YJ3E1EA7KF100012', 35000.00, 0.00, 0.00, 'LEASEABLE');

-- CONDITION REPORTS
INSERT INTO ConditionReport (report_id, kilometers_driven, excess_kilometers, car_number, user_id)
VALUES (1, 120000, 2500, 1004, (SELECT user_id FROM User WHERE username = 'Niels')),
       (2, 86500, 0, 1005, (SELECT user_id FROM User WHERE username = 'Niels')),
       (3, 43200, 1200, 1007, (SELECT user_id FROM User WHERE username = 'Jannick'));

INSERT INTO Damage (damage_id, description, price, report_id)
VALUES (1, 'Small scratch on front bumper', 1800.00, 1),
       (2, 'Worn interior trim', 950.00, 1),
       (3, 'Stone chip in windshield', 2400.00, 3);

-- TOWNS
INSERT INTO Town (town_id, town_name, postal_code)
VALUES (1, 'Copenhagen S', '2300'),
       (2, 'Herlev', '2730'),
       (3, 'Aarhus', '8000');

-- STREET NAMES
INSERT INTO StreetName (street_id, town_id, street_name)
VALUES (1, 1, 'Amagerbrogade'),
       (2, 2, 'Herlev Hovedgade'),
       (3,3, 'Aarhus Hovedgade'),
       (4, 3, 'Aarhus Bymidte');

-- Locations: DS and FDM have their own flags; regular locations have both flags false.
INSERT INTO Location (location_id, street_number, isDS, isFDM, street_id)
VALUES (1, '1', true, false, 1),
       (2, '2', false, true, 2),
       (3, '3', false, false, 3),
       (4, '40', false, false, 4);

INSERT INTO Customer (name, email, phone_number)
VALUES ('Jarl', 'jarl@stud.ek.dk', '10101010'),
       ('Mo',' mo@stud.ek.dk', '20202020'),
       ('Sara','sara@stud.ek.dk', '30303030'),
       ('Lasse', 'lasse@stud.ek.dk', '40404040'),
       ('Mariam', 'mariam@stud.ek.dk', '50505050');


INSERT INTO prepurchase (maximum_kilometers, price, customer_id, car_number)
VALUES (400000, 130000, 1, 1004),
       (300000, 400000, 2, 1005);


INSERT INTO Leasingagreement (car_number, customer_id, is_limited, is_closed, price,
                              maximum_kilometers, start_date, end_date, prepurchase_id,
                              pickup_location_id, dropoff_location_id)
VALUES (1004, 1, true, false, 8000,
     120000, '2026-11-01', '2027-04-01', 1, 1, 2),

    (1005, 2, false, false, 5000, 300000, '2026-12-09',
     '2027-03-09', NULL, 3, 4),
    -- LEASING AGREEMENT WITH is_closed SAT TO FALSE, NOT SHOWING IN LIST OVERVIEW--
    (1007, 5, false, true, 6000, 110000, '2025-03-01',
     '2025-08-01', NULL, 3, 4),
    -- LEASING AGREEMENT OVERDUE IN END DATE > 5 MONTHS--
    (1013, 3, true, false, 9000, 130000, '2025-07-09',
     '2025-12-09', NULL, 3, 4),
    -- CAR IN MAINTENANCE, OVERDUE TO BE CLOSED--
    (1006,4, true, false, 7500, 112000, '2025-03-01',
     '2025-08-01', NULL, 3, 4);

