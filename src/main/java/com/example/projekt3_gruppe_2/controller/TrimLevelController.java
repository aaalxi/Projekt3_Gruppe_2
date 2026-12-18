package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.service.AuthenticationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.TrimLevelService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

//Mikkel

@Controller

//RequestMapping gør at alle metoder i controlleren vil have "/trim-levels" som base-URL.
// Dette betyder, at alle endpoints i denne controller vil starte med "/trim-levels".
// For eksempel, hvis der er en metode med @GetMapping("/create"), vil den fulde URL for denne metode være "/trim-levels/create".
@RequestMapping("/trim-levels")
public class TrimLevelController {

    private final CarService carService;
    private final TrimLevelService trimLevelService;
    private final AuthenticationService auth;

    public TrimLevelController(CarService carService, TrimLevelService trimLevelService, AuthenticationService auth) {
        this.carService = carService;
        this.trimLevelService = trimLevelService;
        this.auth = auth;
    }
//Laver en formel til at lave trimlevelz
    @GetMapping("/create")
    public String createTrimLevelForm(
            @RequestParam(required = false) Integer brandId,
            @ModelAttribute("trimLevel") TrimLevel trimLevel,
            Model model, HttpSession session) {
        if (!auth.canSeeTrimLevels(session)) {
            return "redirect:/dashboard";
        }
        model.addAttribute("brandList", carService.getAllBrands());
        model.addAttribute("equipmentList", trimLevelService.getAllEquipments());

        if (brandId != null) {
            model.addAttribute("modelList", carService.getModelsByBrand(brandId));
        }


        model.addAttribute("selectedBrandId", brandId);
        auth.buildNav(session, model);

        return "createTrimLevel";
    }
//Laver en funktion til at lave trimlevel
    @PostMapping("/create")
    public String createTrimLevel(
            @ModelAttribute("trimLevel") TrimLevel trimLevel,
            @RequestParam(required = false) Integer brandId,
            @RequestParam(required = false) List<Integer> equipmentIds,
            RedirectAttributes redirectAttributes,
            Model model,
            HttpSession session) {
        if (!auth.canSeeTrimLevels(session)) {
            return "redirect:/dashboard";
        }
        try {
            trimLevelService.createTrimLevel(trimLevel, equipmentIds);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Trimlevel created");

            return "redirect:/trim-levels/create";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("brandList", carService.getAllBrands());
            model.addAttribute("equipmentList", trimLevelService.getAllEquipments());
            model.addAttribute("selectedBrandId", brandId);

            if (brandId != null) {
                model.addAttribute("modelList", carService.getModelsByBrand(brandId));
            }

            auth.buildNav(session, model);
            return "createTrimLevel";
        }
    }
}