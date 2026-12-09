package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Customer;
import com.example.projekt3_gruppe_2.service.CustomerService;
import com.example.projekt3_gruppe_2.service.PrePurchaseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PrePurchaseController {

    private final CustomerService customerService;
    private final PrePurchaseService prePurchaseService;

    public PrePurchaseController(CustomerService customerService, PrePurchaseService prePurchaseService) {
        this.customerService = customerService;
        this.prePurchaseService = prePurchaseService;
    }

    @GetMapping("/prepurchase")
    public String showPrePurchases(Model model) {
        model.addAttribute("prePurchases", prePurchaseService.getAllPrePurchaseAgreements());
        return "prepurchaseList";
    }

    @GetMapping("/prepurchase/create")
    public String showCreatePrePurchaseForm(Model model) {
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("frameNumber", "");
        model.addAttribute("customerId", "");
        model.addAttribute("price", "");
        model.addAttribute("maximumKilometers", "");
        return "CreatePrePurchase";
    }

    @PostMapping("/prepurchase/create")
    public String createPrePurchase(@RequestParam(defaultValue = "") String frameNumber,
                                    @RequestParam(defaultValue = "") String customerId,
                                    @RequestParam(defaultValue = "") String price,
                                    @RequestParam(defaultValue = "") String maximumKilometers,
                                    Model model) {
        try {
            prePurchaseService.createPrePurchase(
                    frameNumber,
                    Integer.parseInt(customerId),
                    new BigDecimal(price),
                    Integer.parseInt(maximumKilometers)
            );
            return "redirect:/prepurchase";
        } catch (NumberFormatException e) {
            model.addAttribute("error", "Enter a valid customer, price, and maximum kilometer value.");
            addFormValues(model, frameNumber, customerId, price, maximumKilometers);
            return "CreatePrePurchase";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            addFormValues(model, frameNumber, customerId, price, maximumKilometers);
            return "CreatePrePurchase";
        }
    }

    private void addFormValues(Model model, String frameNumber, String customerId,
                              String price, String maximumKilometers) {
        model.addAttribute("frameNumber", frameNumber);
        model.addAttribute("customerId", customerId);
        model.addAttribute("price", price);
        model.addAttribute("maximumKilometers", maximumKilometers);
        List<Customer> customers = customerService.getAllCustomers();
        model.addAttribute("customers", customers);
    }
}
