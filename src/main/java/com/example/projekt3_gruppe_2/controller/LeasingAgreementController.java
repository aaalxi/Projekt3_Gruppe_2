package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;


@Controller
public class LeasingAgreementController {
    private final LeasingAgreementService leasingAgreementService;
    private final AuthenticationService authenticationService;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;
    //Autowired, dependency / constructor injection Spring
    public LeasingAgreementController(LeasingAgreementService leasingAgreementService,
                                      AuthenticationService authenticationService,
                                      CarService carService,
                                      CustomerService customerService,
                                      LocationService locationService){
        this.leasingAgreementService=leasingAgreementService;
        this.authenticationService=authenticationService;
        this.carService=carService;
        this.customerService=customerService;
        this.locationService=locationService;
    }
    //Ava
    @GetMapping("/leasing")
    public String showLeasingAgreementsList(HttpSession session,
                                            Model model){
        if (!authenticationService.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "a";
        }
        List<LeasingAgreement> leasingAgreements = leasingAgreementService.getActiveAgreements();
        List<Customer> customers = customerService.getAllCustomers();
        List<Car> cars = carService.getAllCars(null, null, null);
        List<Location> locations = locationService.getAll();

        model.addAttribute("leasingAgreements" , leasingAgreements);
        model.addAttribute("customers", customers);
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locations);
        model.addAttribute("today", LocalDate.now());
        authenticationService.buildNav(session, model);
        return "dataregistration/leasingAgreementsList";
    }

    //Ava
    @GetMapping("leasing/create")
    public String getCreateLeasingAgreement(HttpSession session,
                                            Model model){
        if (!authenticationService.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "a";
        }

        //If there aren't any customers
        /*if(customers.isEmpty()){
            model.addAttribute("noCustomers", true);
            return "CreateCustomer";
        }*/
        return showCreateAgreement(session, model, new LeasingAgreement(), null);
    }

    //Ava
    @PostMapping("leasing/create")
    public String postCreateLeasingAgreement(@ModelAttribute LeasingAgreement agreement,
                                             @RequestParam String frameNumber,
                                             @RequestParam(required = false) Integer agreementDays,
                                             @RequestParam String locationType,
                                             HttpSession session,
                                             Model model){
        if(!authenticationService.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "a";
        }
        String error = leasingAgreementService.createLeasingAgreement(agreement, frameNumber, agreementDays, locationType);

        if(error!=null){
            return showCreateAgreement(session, model, agreement, error);
        }
        return "redirect:/leasing";
    }

    //Helper method to PostMapping("leasing/create")
    public String showCreateAgreement(HttpSession session,
                                      Model model,
                                      LeasingAgreement agreement,
                                      String error){

        List<LeasingAgreement> leasingAgreements = leasingAgreementService.getActiveAgreements();
        Map <Integer, String> customersByIdMap = leasingAgreementService.getCustomerNameMap(leasingAgreements);
        List<Car> cars = carService.getAllCars(null, null, CarStatus.LEASEABLE);
        List<Location> locations = locationService.getAll();

        model.addAttribute("leasingAgreement", agreement);
        model.addAttribute("customers", customersByIdMap);
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locations);
        model.addAttribute("noCustomers", customersByIdMap.isEmpty());

        if(error!=null){
            model.addAttribute("error", error);
            return "dataregistration/create";
        }
        authenticationService.buildNav(session, model);
        return "dataregistration/create";
    }

}