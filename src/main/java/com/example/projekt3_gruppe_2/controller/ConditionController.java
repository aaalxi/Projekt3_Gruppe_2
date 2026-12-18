package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.ConditionReport;
import com.example.projekt3_gruppe_2.model.Damage;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.ConditionReportService;
import com.example.projekt3_gruppe_2.service.PriceCalculatorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

//Nicklas, Jesper
@Controller
public class ConditionController {

    private final CarService carService;
    private final AuthenticationService auth;
    private final ConditionReportService conditionReportService;
    private final PriceCalculatorService priceCalculatorService;

    public ConditionController(CarService carService, AuthenticationService auth, ConditionReportService conditionReportService, PriceCalculatorService priceCalculatorService) {
        this.carService = carService;
        this.auth = auth;
        this.conditionReportService = conditionReportService;
        this.priceCalculatorService = priceCalculatorService;
    }

    //Nicklas
    @GetMapping("/conditions")
    public String showConditionReports(HttpSession session, Model model) {
        if (!auth.canSeeConditions(session)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("canCreateConditions", auth.canCreateCondition(session));
        model.addAttribute("conditionReports", conditionReportService.getAllReports());
        auth.buildNav(session, model);
        return "businessdeveloper/ConditionList";
    }

    // Nicklas - Shows one condition report: /conditions/view?id=5
    @GetMapping("/conditions/view")
    public String showConditionReport(@RequestParam int id, Model model, HttpSession session) {
        if (!auth.canSeeConditions(session)) {
            return "redirect:/dashboard";
        }

        ConditionReport report = conditionReportService.getReportById(id);
        if (report == null) {
            return "redirect:/conditions"; // unknown id: back to the list
        }

        model.addAttribute("conditionReport", report);
        model.addAttribute("userWhoCreated", conditionReportService.getUserByReportId(report.getReportId()));
        model.addAttribute("totalCost", priceCalculatorService.calculateFinalAdditionalFee(report));
        model.addAttribute("kilometerFee", priceCalculatorService.calculateKilometerFee(report));
        model.addAttribute("totalDamageCost", priceCalculatorService.getTotalDamagePrice(report));
        addCar(model, report.getCarNumber());
        auth.buildNav(session, model);
        return "businessdeveloper/ConditionView";
    }

    // Jesper - Shows the condition form only for authorized users and lists cars currently in maintenance.
    @GetMapping("/conditions/create")
    public String showConditionFindCar(HttpSession session, Model model) {
        if (!auth.canCreateCondition(session)) {
            return "redirect:/dashboard";
        }

        model.addAttribute("maintenanceCars", carService.getCarsInMaintenance());
        auth.buildNav(session, model);
        return "ConditionFindCar";
    }

    // Nicklas -  Opens the empty report form for one car
    @GetMapping("/conditions/create/new")
    public String showForm(@RequestParam(defaultValue = "0") int carNumber, Model model, HttpSession session) {
        if(!auth.canCreateCondition(session)) {
            return "redirect:/dashboard";
        }
        Car car = carService.getCarByCarNumber(carNumber);

        if (car == null || car.getStatus() != CarStatus.MAINTENANCE) {
            return "redirect:/conditions/create";
        }
        ConditionReport report = new ConditionReport();
        report.setCarNumber(carNumber);

        model.addAttribute("conditionReport", report);
        addCar(model, carNumber);
        auth.buildNav(session, model);
        return "maintenance/ConditionCreate";
    }

    // Nicklas - Spring binds every input to "report", so nothing the user typed is lost
    @PostMapping("/conditions/create/new")
    public String handleForm(@ModelAttribute ConditionReport report,
                             @RequestParam String action,
                             Model model, HttpSession session) {

        if ("addDamage".equals(action)) {
            report.getDamages().add(new Damage());
            addCar(model, report.getCarNumber());
            auth.buildNav(session, model);
            return "maintenance/ConditionCreate"; // report is already in the model with all data
        }

        if ("removeLastDamage".equals(action)) {
            List<Damage> damages = report.getDamages();

            if (!damages.isEmpty()) {
                damages.removeLast();
            }

            addCar(model, report.getCarNumber());
            auth.buildNav(session, model);
            return "maintenance/ConditionCreate"; // report is already in the model with all data
        }

        try {
            conditionReportService.saveReport(report);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            addCar(model, report.getCarNumber());
            auth.buildNav(session, model);
            return "maintenance/ConditionCreate";
        }

        return "redirect:/conditions";
    }

    // Nicklas - The car is not part of the form data, so it must be loaded again on every render
    private void addCar(Model model, int carNumber) {
        model.addAttribute("car", carService.getCarByCarNumber(carNumber));
    }

    private String showFindCarError(String frameNumber, String error, HttpSession session, Model model) {
        model.addAttribute("maintenanceCars", carService.getCarsInMaintenance());
        model.addAttribute("frameNumber", frameNumber);
        model.addAttribute("error", error);
        auth.buildNav(session, model);
        return "ConditionFindCar";
    }
}
