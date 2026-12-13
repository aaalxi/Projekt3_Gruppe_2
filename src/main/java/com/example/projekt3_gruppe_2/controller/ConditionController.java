package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.ConditionReport;
import com.example.projekt3_gruppe_2.model.Damage;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CarService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ConditionController {

    private final CarService carService;
    private final AuthenticationService auth;

    public ConditionController(CarService carService, AuthenticationService auth) {
        this.carService = carService;
        this.auth = auth;
    }

    @GetMapping("/conditions")
    public String showConditionFindCar(HttpSession session, Model model) {
        if (!auth.canSeeConditions(session)) {
            return "redirect:/a";
        }

        model.addAttribute("maintenanceCars", carService.getCarsInMaintenance());
        auth.buildNav(session, model);
        return "ConditionFindCar";
    }

    @GetMapping("/conditions/new")
    public String findCarForConditionReport(
            @RequestParam(required = false) String frameNumber,
            HttpSession session,
            Model model) {
        if (!auth.canSeeConditions(session)) {
            return "redirect:/a";
        }

        Car car = frameNumber == null || frameNumber.isBlank()
                ? null
                : carService.getCarByFrameNumber(frameNumber);
        if (car == null) {
            return showFindCarError(frameNumber, "Car does not exist.", session, model);
        }
        if (car.getStatus() != CarStatus.MAINTENANCE) {
            return showFindCarError(frameNumber, "The car is not in maintenance.", session, model);
        }

        ConditionReport report = new ConditionReport();
        report.getDamages().add(new Damage());
        model.addAttribute("car", car);
        model.addAttribute("conditionReport", report);
        auth.buildNav(session, model);
        return "ConditionReport";
    }

    private String showFindCarError(String frameNumber, String error, HttpSession session, Model model) {
        model.addAttribute("maintenanceCars", carService.getCarsInMaintenance());
        model.addAttribute("frameNumber", frameNumber);
        model.addAttribute("error", error);
        auth.buildNav(session, model);
        return "ConditionFindCar";
    }
}
