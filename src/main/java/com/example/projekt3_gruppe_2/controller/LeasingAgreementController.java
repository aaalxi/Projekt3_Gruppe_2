package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.Customer;
import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.LeasingAgreementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class LeasingAgreementController {

    private final LeasingAgreementService leasingAgreementService;
    private final AuthenticationService authenticationService;
    private final CarService carService;




    public LeasingAgreementController(LeasingAgreementService leasingAgreementService,
                                      AuthenticationService authenticationService,
                                      CarService carService){
        this.leasingAgreementService=leasingAgreementService;
        this.authenticationService=authenticationService;
        this.carService=carService;
    }
    //Ava
    @GetMapping("/leasing")
    public String getLeasingAgreements (HttpSession session,
                           Model model){
        if (!authenticationService.canSeeLeasing(session)){
            model.addAttribute("Not allowed access to: Leasing-agreements");
            return "a";
        }
        List<LeasingAgreement> leasingAgreements = leasingAgreementService.getActiveAgreements();

        model.addAttribute("leasingAgreements" , leasingAgreements);
        model.addAttribute("carStatusMap", leasingAgreementService.getCarStatusMap());
        model.addAttribute("customerNameMap", leasingAgreementService.getCustomerNameMap());
        model.addAttribute("today", LocalDate.now());
        authenticationService.buildNav(session, model);
        return "dataregistration/leasingAgreementsList";
    }
    //Ava
    @GetMapping("leasing/create")
    public String getCreateLeasingAgreement(HttpSession session,
                                            Model model){
        if (!authenticationService.canSeeLeasing(session)){
            model.addAttribute("Not allowed access to: Leasing-agreements");
            return "a";
        }   //to show all customers
        List<Customer> customers = leasingAgreementService.getAllCustomers();

        //If there aren't any customers
        if(customers.isEmpty()){
            model.addAttribute("noCustomers", true);
            return "dataregistration/createAgreement";
        }

        //to show cars
        List<Car> cars = carService.getAllCars(null, null, CarStatus.LEASEABLE);
        model.addAttribute("cars", cars);
        model.addAttribute("customers", customers);
        authenticationService.buildNav(session, model);
        return "dataregistration/create";
    }
    //Ava
    @PostMapping("leasing/create")
    public String postCreateLeasingAgreement(Model model){
        List<Car> cars = carService.getAllCars(null, null, null);
        model.addAttribute("cars", cars);
        return "/leasing";
    }

}