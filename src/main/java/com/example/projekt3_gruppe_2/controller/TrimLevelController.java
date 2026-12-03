package com.example.projekt3_gruppe_2.controller;

import ch.qos.logback.core.model.Model;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.TrimLevelService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

//Mikkel

@Controller
@RequestMapping("/trim-levels")
public class TrimLevelController {
    private final TrimLevelController trimLevelController;
    private final CarService carService;
    private final TrimLevelService trimLevelService;

    public TrimLevelController(TrimLevelController trimLevelController, CarService carService, TrimLevelService trimLevelService) {
        this.trimLevelController = trimLevelController;
        this.carService = carService;
        this.trimLevelService = trimLevelService;
    }
//Laver en formel til at lave trimlevel
    @GetMapping("/create")
    public String createTrimLevelForm(
            @RequestParam(required = false) Integer brandId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(required = false, defaultValue = "1") int step,
            @ModelAttribute("trimLevel") TrimLevel trimLevel,
            Model model) {
        model.addAttribute("brandList", carService.getAllBrands());
        model.addAttribute("equipmentList", trimLevelService.getAllEquipments());

        if (brandId != null) {
            model.addAttribute("modelList", carService.getModelsByBrand(brandId));
        }

        if (step == 1) {
            trimLevel.setModelId(null);
        }

        if (step == 2 && modelId != null) {
            trimLevel.setModelId(modelId);
        }

        model.addAttribute("selectedBrandId", brandId);
        model.addAttribute("selectedModelId", modelId);

        return "createTrimLevel";
    }
//Laver en funktion til at lave trimlevel
    @PostMapping("/create")
    public String createTrimLevel(
            @ModelAttribute("trimLevel") TrimLevel trimLevel,
            @RequestParam(required = false) List<Integer> equipmentIds,
            RedirectAttributes redirectAttributes,
            Model model) {
        try {
            trimLevelService.createTrimLevel(trimLevel, equipmentIds);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Trimlevel created");

            return "redirect:/trim-levels/create";

        } catch (Exception e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("brandList", carService.getAllBrands());
            model.addAttribute("equipmentList",
                    trimLevelService.getAllEquipments());

            if (trimLevel.getModelId() != null) {
                Integer brandId =
                        carService.getBrandIdByModelId(trimLevel.getModelId());

                model.addAttribute("selectedBrandId", brandId);
                model.addAttribute("modelList",
                        carService.getModelsByBrand(brandId));
            }

            return "createTrimLevel";
        }
    }
}