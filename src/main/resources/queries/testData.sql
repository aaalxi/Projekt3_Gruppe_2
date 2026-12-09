-- ALL INSERTION TO TEST DATA IN THIS FILE --

USE projekt3_gruppe_2_db;

INSERT INTO User(username, password_hashed, role)
VALUES
    ( 'F26A', '$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W', 'ADMIN'),
    ( 'Benjamin', '$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W', 'ADMIN'),
    ( 'Niels', '$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W', 'BUSINESS_DEVELOPER');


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
       (6, 5, 'A4');

-- TRIM LEVELS
INSERT INTO TrimLevel (trim_level_id, model_id, trim_level_name)
VALUES (1, 1, 'Life'),
       (2, 1, 'R-Line'),
       (3, 2, 'Pro'),
       (4, 3, 'M Sport'),
       (5, 4, 'Active'),
       (6, 5, 'Long Range'),
       (7, 6, 'S-Line');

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
(7, 10);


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

-- MAINTENANCE
(1006, 6, '5YJ3E1EA7KF100006', 34000.00, 0.00, 0.00, 'MAINTENANCE'),

-- SELLABLE
(1007, 7, 'WAUZZZ8K9DA100007', 25000.00, 33000.00, 138.00, 'SELLABLE'),

-- SOLD
(1008, 1, 'WVWZZZ1KZ6W100008', 17000.00, 24000.00, 125.00, 'SOLD'),

-- MORE TEST CARS
(1009, 2, 'WVWZZZ1KZ6W100009', 22000.00, 28000.00, 132.00, 'LEASEABLE'),
(1010, 3, 'WVWZZZ1KZ6W100010', 25000.00, 32000.00, 0.00, 'LEASEABLE'),
(1011, 4, 'WBA8E91010K100011', 35000.00, 35000.00, 145.00, 'MAINTENANCE'),
(1012, 6, '5YJ3E1EA7KF100012', 35000.00, 0.00, 0.00, 'SELLABLE');

-- TOWNS
INSERT INTO Town (town_id, town_name, postal_code)
VALUES (1, 'Copenhagen', '1050'),
       (2, 'Aarhus', '8000');

-- STREET NAMES
INSERT INTO StreetName (street_id, town_id, street_name)
VALUES (1, 1, 'Test Street'),
       (2, 2, 'Sample Road');

-- Locations: DS and FDM have their own flags; regular locations have both flags false.
INSERT INTO Location (location_id, street_number, isDS, isFDM, street_id)
VALUES (1, '1', true, false, 1),
       (2, '2', false, true, 2),
       (3, '3', false, false, 1);