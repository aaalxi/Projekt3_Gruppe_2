package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.ConditionReportService;
import com.example.projekt3_gruppe_2.service.LeasingAgreementService;
import com.example.projekt3_gruppe_2.service.PrePurchaseService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
public class CarController {

    private final CarService carService;
    private final AuthenticationService auth;
    private final LeasingAgreementService leasingAgreementService;
    private final PrePurchaseService prePurchaseService;
    private final ConditionReportService conditionReportService;

    // Jesper - CarService bruges til at hente valgmuligheder og oprette biler.
    public CarController(CarService carService, AuthenticationService auth,
                         LeasingAgreementService leasingAgreementService,
                         PrePurchaseService prePurchaseService,
                         ConditionReportService conditionReportService) {
        this.carService = carService;
        this.auth = auth;
        this.leasingAgreementService = leasingAgreementService;
        this.prePurchaseService = prePurchaseService;
        this.conditionReportService = conditionReportService;
    }

    // Nicklas
    // WILLIAM - Model er anderledes end brand, da man ellers laver tjek for hvilke models til hvilket brand
    @GetMapping("/cars")
    public String showCars(@RequestParam(required = false) String brand,
                           @RequestParam(name = "model", required = false) String carModel,
                           @RequestParam(required = false) CarStatus status,
                           @RequestParam(defaultValue = "false") boolean searched,
                           HttpSession session, Model model) {
        boolean canEdit = auth.canEditCars(session);

        model.addAttribute("cars", searched ? carService.getAllCars(brand, carModel, status) : List.of());
        model.addAttribute("searched", searched);
        model.addAttribute("brands", carService.getAllBrands());
        model.addAttribute("statuses", CarStatus.values());
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("selectedModel", carModel);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("canEdit", canEdit);
        model.addAttribute("carLinkBase", canEdit ? "/cars/edit" : "/cars/details");

        auth.buildNav(session, model);

        return "car/CarList";
    }

    // Nicklas
    @GetMapping("/cars/details")
    public String carDetails(@RequestParam String frameNumber, Model model, HttpSession session) {
        Car car = carService.getCarByFrameNumber(frameNumber);
        if (car == null) {
            return "redirect:/cars";
        }
        model.addAttribute("car", car);
        model.addAttribute("leasingAgreement", leasingAgreementService.getAgreementsByCarNumber(car.getCarNumber()));
        model.addAttribute("prePurchaseAgreement", prePurchaseService.getPrePurchaseByCarNumber(car.getCarNumber()));
        model.addAttribute("conditionReport", conditionReportService.getReportByCarNumber(car.getCarNumber()));
        model.addAttribute("canSeeLeasing", auth.canSeeLeasing(session));
        model.addAttribute("canSeeConditions", auth.canSeeConditions(session));
        auth.buildNav(session, model);
        return "car/CarDetails";
    }

    // Nicklas
    @GetMapping("/cars/edit")
    public String editCarForm(@RequestParam String frameNumber, HttpSession session, Model model) {
        if (!auth.canEditCars(session)) {
            return "redirect:/cars";
        }

        Car car = carService.getCarByFrameNumber(frameNumber);
        if (car == null) {
            return "redirect:/cars";
        }
        model.addAttribute("car", car);
        model.addAttribute("statuses", CarStatus.values());
        auth.buildNav(session, model);
        return "car/CarEdit";
    }

    // Nicklas
    @PostMapping("/cars/edit")
    public String editCar(@RequestParam String frameNumber,
                          @RequestParam CarStatus status,
                          HttpSession session, Model model) {
        if (!auth.canEditCars(session)) {
            return "redirect:/cars";
        }
        try {
            carService.updateStatus(frameNumber, status);
            return "redirect:/cars";
        } catch (IllegalArgumentException e) {
            model.addAttribute("car", carService.getCarByFrameNumber(frameNumber));
            model.addAttribute("statuses", CarStatus.values());
            model.addAttribute("error", e.getMessage());
            return "car/CarEdit";
        }
    }


    // Jesper - Viser oprettelsesformularen og genindlæser den med valgte modeller og trimniveauer.
    @GetMapping("/cars/create")
    public String showCreateCarForm(
            @ModelAttribute("car") Car car,
            @RequestParam(required = false) Integer brandId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(defaultValue = "false") boolean created,
            Model model, HttpSession session) {
        if (!auth.canCreateCars(session)) {
            return "redirect:/cars";
        }

        List<Brand> brands = carService.getAllBrands();
        List<CarModel> models = new ArrayList<>();
        if (brandId != null) {
            models = carService.getModelsByBrand(brandId);
        }
        if (!carService.containsModel(models, modelId)) {
            modelId = null;
        }

        List<TrimLevel> trimLevels = new ArrayList<>();
        if (modelId != null) {
            trimLevels = carService.getTrimLevelsByModel(modelId);
        }
        if (!carService.containsTrimLevel(trimLevels, car.getTrimLevelId())) {
            car.setTrimLevelId(null);
        }

        model.addAttribute("brands", brands);
        model.addAttribute("models", models);
        model.addAttribute("trimLevels", trimLevels);
        model.addAttribute("selectedBrandId", brandId);
        model.addAttribute("selectedModelId", modelId);
        model.addAttribute("created", created);
        auth.buildNav(session, model);
        return "createCar";
    }

    // Jesper - Kontrollerer formularens valg, sætter standardstatus og opretter bilen.
    @PostMapping("/cars/create")
    public String createCar(
            @ModelAttribute("car") Car car,
            @RequestParam int brandId,
            @RequestParam int modelId,
            Model model, HttpSession session) {
        if (!auth.canCreateCars(session)) {
            return "redirect:/cars";
        }

        List<CarModel> models = carService.getModelsByBrand(brandId);
        List<TrimLevel> trimLevels = carService.getTrimLevelsByModel(modelId);
        boolean selectionsAreValid = carService.containsModel(models, modelId)
                && carService.containsTrimLevel(trimLevels, car.getTrimLevelId());

        if (!selectionsAreValid || !carService.hasValidCarFields(car)) {
            model.addAttribute("brands", carService.getAllBrands());
            model.addAttribute("models", models);
            model.addAttribute("trimLevels", trimLevels);
            model.addAttribute("selectedBrandId", brandId);
            model.addAttribute("selectedModelId", modelId);
            model.addAttribute("created", false);
            model.addAttribute("error", "Check the vehicle details and select a valid brand, model, and trim level.");
            return "createCar";
        }
        if (car.getStatus() == null) {
            car.setStatus(CarStatus.LEASEABLE);
        }
        carService.createCar(car);
        return "redirect:/cars/create?created=true";
    }

}
