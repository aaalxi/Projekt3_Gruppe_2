package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Customer;
import com.example.projekt3_gruppe_2.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

// Jesper - Indeholder forretningslogikken for kundehåndtering.
@Service
public class CustomerService {

    // Jesper - Repositoryet står for at læse og gemme kunder i databasen.
    private final CustomerRepository customerRepository;

    // Jesper - Modtager repositoryet fra Spring ved oprettelse af servicen.
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Jesper - Henter alle kunder gennem repositoryet.
    public List<Customer> getAllCustomers() {
        try {
            return customerRepository.getAllCustomers();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve customers", exception);
        }
    }

    // Jesper - Henter en kunde med det angivne id gennem repositoryet.
    public Customer getCustomerById(int id) {
        try {
            return customerRepository.getCustomerById(id);
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve customer", exception);
        }
    }

    public List<Customer> getCustomersByIds(List<Integer> customerIds) {
        return customerRepository.getCustomersByIds(customerIds);
    }

    // Jesper - Kontrollerer at de påkrævede felter er udfyldt, før kunden gemmes.
    public void createCustomer(Customer c) {
        if (c.getName() == null || c.getName().isBlank()
                || c.getEmail() == null || c.getEmail().isBlank()
                || c.getPhoneNumber() == null || c.getPhoneNumber().isBlank()) {
            throw new IllegalArgumentException("Name, e-mail, and phone number are required.");
        }

        String name = c.getName();
        c.setName(name.substring(0, 1).toUpperCase(Locale.ROOT)
                + name.substring(1).toLowerCase(Locale.ROOT));

        // Jesper - Sender den validerede kunde videre til repositoryet.
        try {
            customerRepository.createCustomer(c);
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save customer", exception);
        }
    }
}
