package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Customer;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

// Jesper - Håndterer html'en, der viser og opretter kunder.
@Controller
public class CustomerController {

    // Jesper - Indeholder funktionerne til at hente og gemme kunder.
    private final CustomerService customerService;
    private final AuthenticationService auth;

    // Jesper - Modtager kundeservicen fra Spring, så controlleren kan bruge den.
    public CustomerController(CustomerService customerService, AuthenticationService auth) {
        this.customerService = customerService;
        this.auth = auth;
    }

    // Jesper - Henter alle kunder og gør listen tilgængelig for kundelist siden.
    @GetMapping("/customers")
    public String showCustomers(Model model, HttpSession session) {
        model.addAttribute("customers", customerService.getAllCustomers());
        auth.buildNav(session, model);
        return "CustomerList";
    }

    // Jesper - Opretter en tom kunde og viser formularen til oprettelse.
    @GetMapping("/customers/create")
    public String showCreateCustomerForm(Model model, HttpSession session) {
        model.addAttribute("customer", new Customer());
        auth.buildNav(session, model);
        return "CreateCustomer";
    }

    // Jesper - Gemmer formularens kunde og sender brugeren til listen ved succes.
    // Jesper - Hvis valideringen fejler, vises formularen igen med værdierne og fejlbeskeden.
    @PostMapping("/customers/create")
    public String createCustomer(@ModelAttribute("customer") Customer customer, Model model) {
        try {
            customerService.createCustomer(customer);
            return "redirect:/customers";
        } catch (IllegalArgumentException e) {
            // Jesper - Sender fejlbeskeden til skabelonen uden at fjerne formularens indtastede værdier.
            model.addAttribute("error", e.getMessage());
            return "CreateCustomer";
        }
    }
}
