package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.LeasingAgreementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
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

    @GetMapping("/leasing")
    public String getLeasingAgreements (HttpSession session,
                           Model model){
        if (!authenticationService.canSeeLeasing(session)){
            model.addAttribute("Not allowed access to: Can see leasing");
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

    @GetMapping("leasing/create")
    public String getCreateLeasingAgreement(){
        return "dataregistration/create";
    }

}