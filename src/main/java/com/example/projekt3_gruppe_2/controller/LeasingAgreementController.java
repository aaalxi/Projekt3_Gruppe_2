package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
    //Ava localhost:8080/leasing SEE OVERVIEW OF ALL LEASING-AGREEMENTS + CREATE NEW BTN
    @GetMapping("/leasing")
    public String showLeasingAgreementsList(HttpSession session,
                                            Model model){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        List<Car> cars = carService.getAllCars(null, null, null);
        model.addAttribute("leasingAgreements" , leasingAgreementService.getActiveAgreements());
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("cars", cars);
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("today", LocalDate.now());
        auth.buildNav(session, model);
        return "dataregistration/agreementsList";
    }

    //Ava SHOW CREATE NEW LEASING AGREEMENT
    @GetMapping("/leasing/create")
    public String showCreateLeasingAgreement(HttpSession session, Model model){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        return helperMethod(session, model, new LeasingAgreement(), null, false);
    }

    //Ava CREATING NEW LEASING AGREEMENT
    @PostMapping("/leasing/create")
    public String createLeasingAgreement(@ModelAttribute LeasingAgreement agreement,
                                         @RequestParam String frameNumber,
                                         @RequestParam(required = false) Integer agreementDays,
                                         HttpSession session,
                                         Model model){
        if(!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        String error = leasingAgreementService.createLeasingAgreement(agreement, frameNumber,
                agreementDays);

        if(error!=null){
            return helperMethod(session, model, agreement, error, false);
        }
        return "redirect:/leasing"; //CONTROLLER /LEASING ENDPOINT
    }

    //Ava HELPER METHOD TO POST("leasing/create") and GET("leasing/create")
    public String helperMethod(HttpSession session,
                               Model model,
                               LeasingAgreement agreement,
                               String error,
                               boolean showOneAgreement){


        if(customers.isEmpty()){
            model.addAttribute("noCustomers", true);
            return "CreateCustomer";
        }
        List<Car> cars = carService.getAllCars(null, null, CarStatus.LEASEABLE);
        if(showOneAgreement){
            model.addAttribute("customer",
                    customerService.getCustomerById(agreement.getCustomerId()));
            model.addAttribute("car", carService.getCarByCarNumber(agreement.getCarNumber()));
        } else{
            List<Customer> customers = customerService.getAllCustomers();

            if(customers.isEmpty()){
                model.addAttribute("noCustomers", true);
                return "CreateCustomer";
            }
            List<Car> cars = carService.getAllCars(null)
            model.addAttribute("customers", customers);
            model.addAttribute("cars", cars);
        }
        model.addAttribute("agreement", agreement);
        model.addAttribute("locations", locationService.getAll());
        model.addAttribute("noCustomers", customers.isEmpty());

        if(error!=null){
            model.addAttribute("error", error);
            return "dataregistration/createAgreements";
        }
        auth.buildNav(session, model);
        return "dataregistration/createAgreements";
    }

    //Ava SHOW ONE LEASING AGREEMENT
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
        model.addAttribute("editMode", false);
        helperMethod(session, model, agreement, null, true);
        return "dataregistration/showEditAgreement";
    }


    //Ava EDIT ONE LEASING AGREEMENT
    @GetMapping("/leasing/{agreementId}/edit")
    public String editAgreement(HttpSession session,
                                    Model model,
                                    @PathVariable int agreementId){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        LeasingAgreement agreement = leasingAgreementService.getById(agreementId);

        model.addAttribute("editMode", true);
        helperMethod(session, model, agreement, null, true);
        return "dataregistration/showEditAgreement";
    }

    //Ava SAVE THE EDITED LEASING AGREEMENT
    @PostMapping("/leasing/{agreementId}/edit")
    public String editAgreement(HttpSession session,
                                Model model,
                                @PathVariable int agreementId,
                                @ModelAttribute LeasingAgreement agreement,
                                @RequestParam (required = false) Integer extendDays){
        if (!auth.canSeeLeasing(session)){
            model.addAttribute("error", "Not allowed access to: Leasing-agreements");
            return "redirect:/dashboard";
        }
        try{
            leasingAgreementService.updateLeasingAgreement(agreementId, agreement);
            return "redirect:/leasing";
        }catch (IllegalArgumentException e){
            LeasingAgreement existingAgreement = leasingAgreementService.getById(agreementId);
            if (existingAgreement == null){
                return "redirect:/leasing";
            }
            agreement.setAgreementId(agreementId);
            model.addAttribute("editMode", true);
            helperMethod(session, model, agreement, e.getMessage(), true);
            return "dataregistration/showEditAgreement";
        }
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

}