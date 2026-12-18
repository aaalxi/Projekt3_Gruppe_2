Projekt3_Gruppe_2

Eksamensprojekt Bilabonnement A/S
 
This project is a web-application build with Spring Boot,
build for Bilabonnnement case, where its possible to register cars and leasingagreements.
 
Technology used and has to be installed before run:
* Java JDK 21
* MySQL Server
* MySQL Workbench
(IntelliJ)
 

Project from github:
* Open in IntelliJ
* Clone project from this repository
* Open IntelliJ
* Wait for Maven to get dependencies
* The project SDK has to be JDK 21
 
Dependencies has to be added:
* Spring Boot Dev Tools
* Spring Web
* Thymeleaf
* JDBC API
* MySQL Driver

Run queries to create database and tables:
To create the Database and tables Path: main > resources > queries: Run: only run the queries and not the application in IntelliJ at this point.
* Open createDB.sql and Run (as root)
* Open createUser.sql and Run
* Open testData.sql and Run
 
Tables and queries are made for test environment, and will drop all tables when Run. Changes won't be saved anywhere if tables are dropped. The query for testData.sql will insert some data for demonstration purposes.

 
Run the Application Path: main > java > com > example > projekt3_gruppe_2 > Projekt3Gruppe2Application

Log in: 
* Find the main application class and Run.
* Open http://localhost:8080
* Log in with username = 'demo' og password = 'demo' 
* Password has to be all lower case (!).
* Other usernames: 'Jannick', 'Benjamin', 'Niels' 


