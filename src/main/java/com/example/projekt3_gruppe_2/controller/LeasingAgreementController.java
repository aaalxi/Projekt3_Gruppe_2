package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

//Ava
@Controller
public class LeasingAgreementController {
    private final LeasingAgreementService leasingAgreementService;
    private final AuthenticationService auth;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;
    private final PrePurchaseService prepurchaseService;
    //Autowired, dependency / constructor injection Spring
    public LeasingAgreementController(LeasingAgreementService leasingAgreementService,
                                      AuthenticationService auth,
                                      CarService carService,
                                      CustomerService customerService,
                                      LocationService locationService,
                                      PrePurchaseService prepurchaseService){
        this.leasingAgreementService=leasingAgreementService;
        this.auth=auth;
        this.carService=carService;
        this.customerService=customerService;
        this.locationService=locationService;
        this.prepurchaseService=prepurchaseService;
    }
    //Ava localhost:8080/leasing SEE OVERVIEW OF ALL LEASING-AGREEMENTS
    @GetMapping("/leasing")
    public String showLeasingAgreementsList(HttpSession session,
                                            Model model){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        List<Car> cars = carService.getAllCars(null, null, null);
        model.addAttribute("leasingAgreements" , leasingAgreementService.getAllLeasingAgreements());
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("today", LocalDate.now());
        auth.buildNav(session, model);
        return "dataregistration/agreementsList";
    }

    //Ava SHOW PAGE FOR CREATE NEW AGREEMENT
    @GetMapping("/leasing/create")
    public String showCreateLeasingAgreement(HttpSession session,
                                             Model model){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        boolean hasCustomers = helperCreateAgreement(session, model,
                new LeasingAgreement(), null);
        if(!hasCustomers){
            return "CreateCustomer";
        }
        return "dataregistration/createAgreements";
    }

    //Ava CREATING NEW LEASING AGREEMENT
    @PostMapping("/leasing/create")
    public String createLeasingAgreement(@ModelAttribute LeasingAgreement agreement,
                                         @RequestParam String frameNumber,
                                         @RequestParam (required = false) Integer agreementDays,
                                         HttpSession session,
                                         Model model){
        if(!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        System.out.println("========== DEBUG LEASING ==========");
        System.out.println("Start date: " + agreement.getStartDate());
        System.out.println("Prepurchase ID: " + agreement.getPrepurchaseId());
        System.out.println("Frame number: " + frameNumber);
        System.out.println("Agreement days: " + agreementDays);
        System.out.println("===================================");
        String error = leasingAgreementService.createLeasingAgreement(agreement, frameNumber, agreementDays);
        //Check if customer list is empty
        if(error!=null){
            boolean hasCustomers = helperCreateAgreement(session, model, agreement, error);
            if(!hasCustomers){
                return "CreateCustomer";
            }
            return "dataregistration/createAgreements";
        }
        return "redirect:/leasing"; //CONTROLLER /LEASING ENDPOINT
    }

    //Ava HELPER METHOD TO POST("leasing/create") and GET("leasing/create") TRUE IF LIST IS NOT EMPTY
    public boolean helperCreateAgreement(HttpSession session,
                                        Model model,
                                        LeasingAgreement agreement,
                                        String error){

        List<Customer> customers = customerService.getAllCustomers();
        List<Car> cars = carService.getAllCars(null, null, CarStatus.LEASEABLE);

        model.addAttribute("agreement", agreement);
        model.addAttribute("customers", customers);
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("noCustomers", customers.isEmpty());
        model.addAttribute("prepurchaseList", prepurchaseService.getAllPrePurchaseAgreements());

        if(error!=null){
            model.addAttribute("error", error);
        }
        auth.buildNav(session, model);
        return !customers.isEmpty(); //return value boolean
    }

    //Ava SHOW ONE LEASING AGREEMENT DETAILS
    @GetMapping("/leasing/{agreementId}/show")
    public String showAgreement(HttpSession session,
                                    Model model,
                                    @PathVariable int agreementId){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        LeasingAgreement agreement = leasingAgreementService.getById(agreementId);
        if(agreement == null){
            model.addAttribute("error", "Agreement doesn't exist");
            return "redirect:/leasing";
        }
        helperEditAgreement(session, model, agreement, null, false);
        return "dataregistration/showEditAgreement";
    }

    //Ava SHOW EDIT ONE LEASING AGREEMENT
    @GetMapping("/leasing/{agreementId}/edit")
    public String editAgreement(HttpSession session,
                                    Model model,
                                    @PathVariable int agreementId){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        LeasingAgreement agreement = leasingAgreementService.getById(agreementId);
        if(agreement ==null){
            model.addAttribute("error", "Agreement doesn't exist");
            return "redirect:/leasing";
        }
       helperEditAgreement(session, model, agreement, null, true);
        return "dataregistration/showEditAgreement";
    }

    //Ava SAVE THE EDITED LEASING AGREEMENT
    @PostMapping("/leasing/{agreementId}/edit")
    public String editAgreement(HttpSession session,
                                Model model,
                                @PathVariable int agreementId,
                                @ModelAttribute LeasingAgreement agreement,
                                @RequestParam (required = false) Integer agreementDays){

        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        try{ //HAPPY PATH
            leasingAgreementService.updateLeasingAgreement(agreementId, agreement, agreementDays);
            return "redirect:/leasing";
        }catch (IllegalArgumentException e){  //EXCEPTION FLOW
            LeasingAgreement existingAgreement = leasingAgreementService.getById(agreementId);
            if(existingAgreement==null){
                return "redirect:/leasing";
            }
            //Values not submitted with the form
            agreement.setAgreementId(agreementId);
            agreement.setCustomerId(existingAgreement.getCustomerId());
            agreement.setCarNumber(existingAgreement.getCarNumber());
            helperEditAgreement(session, model, agreement, null, true);
            model.addAttribute("error", e.getMessage());
        }
        return "dataregistration/showEditAgreement";
    }

    //Ava
    public void helperEditAgreement(HttpSession session,
                                    Model model,
                                    LeasingAgreement agreement,
                                    String error,
                                    boolean editMode){
        //Customer and Car has to come from the agreement(not changed in db) others set from Form (in service .update)
        Customer customer = customerService.getCustomerById(agreement.getCustomerId());
        model.addAttribute("customer", customer);
        model.addAttribute("agreement", agreement);
        model.addAttribute("car", carService.getCarByCarNumber(agreement.getCarNumber()));
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("editMode", editMode);
        if(error!=null){
            model.addAttribute("error", error);
        }
        auth.buildNav(session, model);
    }

    //Ava Btn
    @PostMapping("/leasing/{agreementId}/close")
    public String closeAgreement(HttpSession session,
                                 Model model,
                                 @PathVariable int agreementId){
        if (!auth.canSeeLeasing(session)){
            return "redirect:/dashboard";
        }
        LeasingAgreement agreement = leasingAgreementService.getById(agreementId);
        if(agreement==null){
            return "redirect:/leasing";
        }
        try{
            leasingAgreementService.endAgreement(agreementId);
            agreement = leasingAgreementService.getById(agreementId);
            helperEditAgreement(session, model, agreement, null, false);
            model.addAttribute("success", "Agreement is closed");
        } catch (IllegalArgumentException e){
            helperEditAgreement(session, model, agreement, e.getMessage(), false);
        }
        return "dataregistration/showEditAgreement";
    }

    //Nicklas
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
        LeasingAgreement agreement = leasingAgreementService.getById(id);
        if (agreement == null) {
            return "redirect:/leasing";
        }
        Car car = carService.getCarByCarNumber(agreement.getCarNumber());
        Customer customer = customerService.getCustomerById(agreement.getCustomerId());
        Location pickupLocation = locationService.getLocationById(agreement.getPickupLocationId());
        Location dropoffLocation = locationService.getLocationById(agreement.getDropoffLocationId());

        model.addAttribute("agreement", agreement);
        model.addAttribute("car", car);
        model.addAttribute("customer", customer);
        model.addAttribute("pickupLocation", pickupLocation);
        model.addAttribute("dropoffLocation", dropoffLocation);
        auth.buildNav(session, model);
        return "LeasingDetails";
    }
}