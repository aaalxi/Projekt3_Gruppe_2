package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Brand;
import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarModel;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import com.example.projekt3_gruppe_2.service.CarService;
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

    // Jesper - CarService bruges til at hente valgmuligheder og oprette biler.
    public CarController(CarService carService) {
        this.carService = carService;
    }

    // Jesper - Viser oprettelsesformularen og genindlæser den med valgte modeller og trimniveauer.
    @GetMapping("/cars/create")
    public String showCreateCarForm(
            @ModelAttribute("car") Car car,
            @RequestParam(required = false) Integer brandId,
            @RequestParam(required = false) Integer modelId,
            @RequestParam(defaultValue = "false") boolean created,
            Model model) {

        List<Brand> brands = carService.getAllBrands();
        List<CarModel> models = new ArrayList<>();
        if (brandId != null) {
            models = carService.getModelsByBrand(brandId);
        }
        if (!containsModel(models, modelId)) {
            modelId = null;
        }

        List<TrimLevel> trimLevels = new ArrayList<>();
        if (modelId != null) {
            trimLevels = carService.getTrimLevelsByModel(modelId);
        }
        if (!containsTrimLevel(trimLevels, car.getTrimLevelId())) {
            car.setTrimLevelId(null);
        }

        model.addAttribute("brands", brands);
        model.addAttribute("models", models);
        model.addAttribute("trimLevels", trimLevels);
        model.addAttribute("selectedBrandId", brandId);
        model.addAttribute("selectedModelId", modelId);
        model.addAttribute("created", created);
        return "createCar";
    }

    // Jesper - Kontrollerer formularens valg, sætter standardstatus og opretter bilen.
    @PostMapping("/cars/create")
    public String createCar(
            @ModelAttribute("car") Car car,
            @RequestParam int brandId,
            @RequestParam int modelId,
            Model model) {

        List<CarModel> models = carService.getModelsByBrand(brandId);
        List<TrimLevel> trimLevels = carService.getTrimLevelsByModel(modelId);
        boolean selectionsAreValid = containsModel(models, modelId)
                && containsTrimLevel(trimLevels, car.getTrimLevelId());

        if (!selectionsAreValid || !hasValidCarFields(car)) {
            model.addAttribute("brands", carService.getAllBrands());
            model.addAttribute("models", models);
            model.addAttribute("trimLevels", trimLevels);
            model.addAttribute("selectedBrandId", brandId);
            model.addAttribute("selectedModelId", modelId);
            model.addAttribute("created", false);
            model.addAttribute("error", "Kontrollér bilens oplysninger, og vælg gyldigt mærke, model og trimniveau.");
            return "createCar";
        }

        if (car.getStatus() == null) {
            car.setStatus(CarStatus.LEASEABLE);
        }
        carService.createCar(car);
        return "redirect:/cars/create?created=true";
    }

    private boolean containsModel(List<CarModel> models, Integer modelId) {
        if (modelId == null) {
            return false;
        }
        for (CarModel carModel : models) {
            if (carModel.getModelId() == modelId) {
                return true;
            }
        }
        return false;
    }

    private boolean containsTrimLevel(List<TrimLevel> trimLevels, Integer trimLevelId) {
        if (trimLevelId == null) {
            return false;
        }
        for (TrimLevel trimLevel : trimLevels) {
            if (trimLevel.getTrimLevelId() == trimLevelId) {
                return true;
            }
        }
        return false;
    }

    private boolean hasValidCarFields(Car car) {
        if (car.getCarNumber() <= 0) {
            return false;
        }
        if (car.getFrameNumber() == null || car.getFrameNumber().isBlank()) {
            return false;
        }
        if (car.getSteelPrice() == null || car.getSteelPrice().signum() < 0) {
            return false;
        }
        if (car.getRegistrationFee() == null || car.getRegistrationFee().signum() < 0) {
            return false;
        }
        return car.getCo2Emission() >= 0;
    }
}
