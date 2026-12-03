-- ALL INSERTION TO TEST DATA IN THIS FILE --

USE projekt3_gruppe_2_db;

INSERT INTO User(user_name, password_hashed, role)
    VALUES
        ( 'F26A', '$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W', 'ADMIN'),
        ( 'Benjamin', '$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W', 'ADMIN'),
        ( 'Niels', '$2a$10$/h8upgAMsvJs6knWd.WtXOKXF1gbgYdq3aVwJrzFGPcFbvvr81C9W', 'ADMIN');