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


@Controller
public class LeasingAgreementController {
    private final LeasingAgreementService leasingAgreementService;
    private final AuthenticationService auth;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;
    //Autowired, dependency / constructor injection Spring
    public LeasingAgreementController(LeasingAgreementService leasingAgreementService,
                                      AuthenticationService auth,
                                      CarService carService,
                                      CustomerService customerService,
                                      LocationService locationService){
        this.leasingAgreementService=leasingAgreementService;
        this.auth=auth;
        this.carService=carService;
        this.customerService=customerService;
        this.locationService=locationService;
    }
    //Ava
    @GetMapping("/leasing")
    public String showLeasingAgreementsList(HttpSession session,
                                            Model model){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "Dashboard";
        }
        List<Car> cars = carService.getAllCars(null, null, null);
        model.addAttribute("leasingAgreements" , leasingAgreementService.getActiveAgreements());
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("today", LocalDate.now());
        auth.buildNav(session, model);
        return "dataregistration/leasingAgreementsList";
    }

    //Ava
    @GetMapping("leasing/create")
    public String showCreateLeasingAgreement(HttpSession session, Model model){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "Dashboard";
        }

        auth.buildNav(session, model);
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
        if(!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "Dashboard";
        }
        String error = leasingAgreementService.createLeasingAgreement(agreement, frameNumber,
                agreementDays, locationType);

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

        List<Customer> customers = customerService.getAllCustomers();
        if(customers.isEmpty()){
            model.addAttribute("noCustomers", true);
            return "CreateCustomer";
        }
        List<Car> cars = carService.getAllCars(null, null, CarStatus.LEASEABLE);
        List<Location> locations = locationService.getAll();


        model.addAttribute("leasingAgreement", agreement);
        model.addAttribute("customers", customers);
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locations);
        model.addAttribute("noCustomers", customers.isEmpty());

        if(error!=null){
            model.addAttribute("error", error);
            return "dataregistration/create";
        }
        auth.buildNav(session, model);
        return "dataregistration/create";
    }

    @GetMapping("/overview/leasing")
    public String showLeasingOverview(Model model, HttpSession session) {
        LeasedCarsOverview overview = leasingAgreementService.getLeasedCarsOverview();
        List<LeasingAgreement> agreements = overview.getAgreements();

        model.addAttribute("agreements", agreements);
        model.addAttribute("count", overview.getCount());
        model.addAttribute("totalMonthlyIncome", overview.getTotalMonthlyIncome());

        model.addAttribute("carMap", leasingAgreementService.getCarMap(agreements));
        model.addAttribute("customerNameMap", leasingAgreementService.getCustomerNameMap(agreements));

        auth.buildNav(session, model);
        return "businessdeveloper/LeasingOverview";
    }

    // Nicklas GET for leasing agreement details for Buisness manager
    @GetMapping("/leasing/detail")
    public String showLeasingDetail(@RequestParam int id, Model model, HttpSession session) {
        LeasingAgreement agreement = leasingAgreementService.getLeasingAgreementById(id);
        if (agreement == null) {
            return "redirect:/leasing";
        }

        Car car = carService.getCarByCarNumber(agreement.getCarNumber());

        Customer customer = null;
        if (agreement.getCustomerId() != null) {
            customer = customerService.getCustomerById(agreement.getCustomerId());
        }

        Location pickupLocation = null;
        if (agreement.getPickupLocationId() != null) {
            pickupLocation = locationService.getLocationById(agreement.getPickupLocationId());
        }

        Location dropoffLocation = null;
        if (agreement.getDropoffLocationId() != null) {
            dropoffLocation = locationService.getLocationById(agreement.getDropoffLocationId());
        }

        model.addAttribute("agreement", agreement);
        model.addAttribute("car", car);
        model.addAttribute("customer", customer);
        model.addAttribute("pickupLocation", pickupLocation);
        model.addAttribute("dropoffLocation", dropoffLocation);
        auth.buildNav(session, model);

        return "LeasingDetails";
    }

}