package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Jesper - Udfører databaseforespørgsler for kundedata.
@Repository
public class CustomerRepository {

    // Jesper - Giver adgang til databaseforbindelsen.
    @Autowired
    DataSource dataSource;

    // Jesper - Modtager datakilden fra Spring for at kunne åbne forbindelser til databasen.
    public CustomerRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Jesper - Henter alle kunder sorteret efter deres id.
    public List<Customer> getAllCustomers() {
        // Jesper - Vælger kundens id og kontaktoplysninger fra kundetabellen.
        String sql = """
                SELECT customer_id, name, email, phone_number
                FROM Customer
                ORDER BY customer_id
                """;
        // Jesper - Samler de kunder, der læses fra forespørgslen.
        List<Customer> customers = new ArrayList<>();

        // Jesper - Lukker automatisk databaseobjekterne, når forespørgslen er færdig.
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            // Jesper - Omdanner hver række fra databasen til et Customer-objekt.
            while (resultSet.next()) {
                customers.add(new Customer(
                        resultSet.getInt("customer_id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone_number")
                ));
            }
            return customers;
        } catch (SQLException exception) {
            // Jesper - Giver en tydelig fejl videre, hvis kundeoplysningerne ikke kan hentes.
            throw new IllegalStateException("Could not retrieve customers", exception);
        }
    }

    // Jesper - Finder og returnerer kunden med det angivne id eller null, hvis kunden mangler.
    public Customer getCustomerById(int id) {
        // Jesper - Forespørgsel til at hente én kunde efter id.
        String sql = """
                SELECT customer_id, name, email, phone_number
                FROM Customer
                WHERE customer_id = ?
                """;

        // Jesper - Binder id'et til forespørgslen og læser resultatet.
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                // Jesper - Returnerer null, hvis forespørgslen ikke fandt en kunde.
                if (!resultSet.next()) {
                    return null;
                }
                // Jesper - Omdanner den fundne række til et Customer-objekt.
                return new Customer(
                        resultSet.getInt("customer_id"),
                        resultSet.getString("name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone_number")
                );
            }
        } catch (SQLException exception) {
            // Jesper - Giver en tydelig fejl videre, hvis kunden ikke kan hentes fra databasen.
            throw new IllegalStateException("Could not retrieve customer", exception);
        }
    }

    // Jesper - Opretter en kunde i databasen; metoden synkroniseres for at beskytte id-tildelingen.
     public synchronized void createCustomer(Customer c) {
        // Jesper - Finder næste id, fordi tabellen ikke er defineret med automatisk id-tælling.
        String nextIdSql = "SELECT COALESCE(MAX(customer_id), 0) + 1 FROM Customer";
        // Jesper - Indsætter id, navn, e-mail og telefonnummer som parametre.
        String insertSql = """
                INSERT INTO Customer (customer_id, name, email, phone_number)
                VALUES (?, ?, ?, ?)
                """;

        // Jesper - Åbner en databaseforbindelse, som lukkes automatisk efter brug.
        try (Connection connection = dataSource.getConnection()) {
            int customerId;
            // Jesper - Henter det næste ledige id fra kundetabellen.
            try (PreparedStatement statement = connection.prepareStatement(nextIdSql);
                 ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                customerId = resultSet.getInt(1);
            }

            // Jesper - Indsætter kundens oplysninger i databasen.
            try (PreparedStatement statement = connection.prepareStatement(insertSql)) {
                statement.setInt(1, customerId);
                statement.setString(2, c.getName());
                statement.setString(3, c.getEmail());
                statement.setString(4, c.getPhoneNumber());
                statement.executeUpdate();
            }
            // Jesper - Opdaterer objektet med det id, som blev tildelt i databasen.
            c.setCustomerId(customerId);
        } catch (SQLException exception) {
            // Jesper - Giver en tydelig fejl videre, hvis kunden ikke kan gemmes.
            throw new IllegalStateException("Could not save customer", exception);
        }
    }
}
