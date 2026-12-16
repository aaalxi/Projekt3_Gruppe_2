package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Jesper - Udfører databaseforespørgsler for kundedata.
@Repository
public class CustomerRepository {

    // Jesper - Giver adgang til databaseforbindelsen.
    private final DataSource dataSource;

    // Jesper - Modtager datakilden fra Spring for at kunne åbne forbindelser til databasen.
    public CustomerRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Jesper - Henter alle kunder sorteret efter deres id.
    public List<Customer> getAllCustomers() throws SQLException {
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
        }
    }

    // Jesper - Finder og returnerer kunden med det angivne id eller null, hvis kunden mangler.
    public Customer getCustomerById(int id) throws SQLException {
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
        }
    }

    // Jesper - Opretter en kunde i databasen og bruger tabellens automatisk genererede id.
    public void createCustomer(Customer c) throws SQLException {
        String insertSql = """
                INSERT INTO Customer (name, email, phone_number)
                VALUES (?, ?, ?)
                """;

        // Jesper - Åbner en databaseforbindelse, som lukkes automatisk efter brug.
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, c.getName());
            statement.setString(2, c.getEmail());
            statement.setString(3, c.getPhoneNumber());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Creating customer failed; no ID was returned");
                }
                c.setCustomerId(generatedKeys.getInt(1));
            }
        }
    }

    public List<Customer> getCustomersByIds(List<Integer> customerIds) {
        List<Customer> customers = new ArrayList<>();

        if (customerIds.isEmpty()) {
            return customers;
        }

        // Build "?, ?, ?" - one ? for each customer ID
        String placeholders = "?";
        for (int i = 1; i < customerIds.size(); i++) {
            placeholders = placeholders + ", ?";
        }

        String sql = "SELECT customer_id, name, email, phone_number " +
                "FROM Customer " +
                "WHERE customer_id IN (" + placeholders + ")";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Fill the ? marks with customer IDs
            int index = 1;
            for (int customerId : customerIds) {
                statement.setInt(index, customerId);
                index++;
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    customers.add(new Customer(
                            resultSet.getInt("customer_id"),
                            resultSet.getString("name"),
                            resultSet.getString("email"),
                            resultSet.getString("phone_number")
                    ));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve customers", exception);
        }

        return customers;
    }
}
