package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.Customer;
import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import com.example.projekt3_gruppe_2.service.*;
import jakarta.servlet.http.HttpSession;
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
    private final LeasingAgreementService leasingAgreementService;
    private final CarService carService;
    private final AuthenticationService auth;

    public PrePurchaseController(CustomerService customerService, PrePurchaseService prePurchaseService, AuthenticationService auth, CarService carService, LeasingAgreementService leasingAgreementService) {
        this.customerService = customerService;
        this.prePurchaseService = prePurchaseService;
        this.auth = auth;
        this.carService = carService;
        this.leasingAgreementService = leasingAgreementService;
    }

    @GetMapping("/prepurchase")
    public String showPrePurchases(Model model, HttpSession session) {
        model.addAttribute("prePurchases", prePurchaseService.getAllPrePurchaseAgreements());
        auth.buildNav(session, model);
        return "prepurchaseList";
    }

    @GetMapping("/prepurchase/create")
    public String showCreatePrePurchaseForm(Model model, HttpSession session) {
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("frameNumber", "");
        model.addAttribute("customerId", "");
        model.addAttribute("price", "");
        model.addAttribute("maximumKilometers", "");
        auth.buildNav(session, model);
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

    @GetMapping("/prepurchase/details")
    public String prePurchaseDetails(@RequestParam int id, Model model, HttpSession session) {
        PrePurchaseAgreement agreement = prePurchaseService.getPrePurchaseById(id);
        if (agreement == null) {
            return "redirect:/prepurchase";
        }

        // ADJUST: use your real getter, e.g. getCustomerId() or getId()
        Customer customer = customerService.getAllCustomers().stream()
                .filter(c -> c.getCustomerId() == agreement.getCustomerId())
                .findFirst().orElse(null);

        // ADJUST: use your real lookup by car number
        Car car = carService.getCarByCarNumber(agreement.getCarNumber());

        model.addAttribute("agreement", agreement);
        model.addAttribute("customer", customer);
        model.addAttribute("car", car);
        model.addAttribute("leasing", leasingAgreementService.getLeasingByPrepurchaseId(id));
        auth.buildNav(session, model);
        return "PrePurchaseDetail";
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
