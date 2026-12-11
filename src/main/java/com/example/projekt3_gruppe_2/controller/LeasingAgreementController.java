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
    private final AuthenticationService authenticationService;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;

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
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "a";
        }
        List<Customer> customers = customerService.getAllCustomers();
        //If there aren't any customers
        if(customers.isEmpty()){
            model.addAttribute("noCustomers", true);
            return "CreateCustomer";
        }
        return showCreateAgreement(session, model, new LeasingAgreement(), null);
    }

    //Ava
    @PostMapping("leasing/create")
    public String postCreateLeasingAgreement(@RequestParam int customerId,
                                             @RequestParam String frameNumber,
                                             @RequestParam boolean limited,
                                             @RequestParam(required = false) Integer agreementDays,
                                             @RequestParam String locationType,
                                             @RequestParam(required = false) Integer pickupLocationId,
                                             @RequestParam(required = false) Integer dropoffLocationId,
                                             @ModelAttribute LeasingAgreement agreement, HttpSession session,
                                             Model model){
        if(!authenticationService.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "a";

        }

        //Check if Customer exists
        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null){
            model.addAttribute("error" , "Customer does not exist");
            return "CreateCustomer";
        }

        //Check if car exists and is leasable
        Car car = carService.getCarByFrameNumber(frameNumber);
        if(car == null ||car.getStatus() != CarStatus.LEASEABLE){
            return showCreateAgreement(session, model, agreement, "Car is not available for leasing");
        }

        //Check agreement type, 1095 days = 36 months
        if (!agreement.isLimited()){
            if(agreementDays == null ||agreementDays < 90 || agreementDays > 1095){
                return showCreateAgreement(session, model, agreement, "Duration must be between 90 and 1095 days");
            }

        }
        //Find location
        if(pickupLocationId == null ||dropoffLocationId == null){
            return showCreateAgreement(session, model, agreement, "Choose pickup and dropoff locations");
        }

        Location pickupLocation = locationService.getLocationById(pickupLocationId);
        Location dropoffLocation = locationService.getLocationById(dropoffLocationId);

        //Check if locations exist
        if(pickupLocation == null || dropoffLocation == null){
            return showCreateAgreement(session, model, agreement, "Location does not exist");
        }

        //DS: pickup must be DS and dropoff FDM
        if(locationType.equals("DS")){
            if(!pickupLocation.isDS() || !dropoffLocation.isFDM()){
                return showCreateAgreement(session, model, agreement, "Choose DS pickup and FDM dropoff");
            }
        }

        else if(locationType.equals("OWN_ADRESS")){
            if(pickupLocation.isDS() || pickupLocation.isFDM() || dropoffLocation.isDS() || dropoffLocation.isFDM()){
                return showCreateAgreement(session, model, agreement, "Choose Bilabonnement adresses");
            }
        }
            car.setFrameNumber(frameNumber);
            agreement.setCarNumber(car.getCarNumber());
            agreement.setLimited(limited);
            agreement.setPickupLocationId(pickupLocation.getLocationId());
            agreement.setDropoffLocationId(dropoffLocation.getLocationId());
            //Create the leasing agreement, MANGLER AGREEMENT-DAYS
            leasingAgreementService.createLeasingAgreement(agreement, agreementDays);
            return "redirect:/leasing";

    }

    private String showCreateAgreement(HttpSession session,
                                       Model model,
                                       LeasingAgreement agreement,
                                       String error){
        List<Customer> customers = customerService.getAllCustomers();
        List<Car> cars = carService.getAllCars(null, null, CarStatus.LEASEABLE);
        List<Location> locations = locationService.getAll();
        model.addAttribute("leasingAgreement", agreement);
        model.addAttribute("customers", customers);
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locations);
        model.addAttribute("noCustomers", customers.isEmpty());
        if(error!=null){
            model.addAttribute("error", error);
        }
        authenticationService.buildNav(session, model);
        return "dataregistration/create";
    }

}