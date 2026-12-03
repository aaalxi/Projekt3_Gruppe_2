package com.example.projekt3_gruppe_2.controller;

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

        var brands = carService.getAllBrands();
        var models = brandId == null ? List.<CarModel>of()
                : carService.getModelsByBrand(brandId);
        Integer requestedModelId = modelId;
        boolean modelBelongsToBrand = requestedModelId != null && models.stream()
                .anyMatch(carModel -> carModel.getModelId() == requestedModelId);
        if (!modelBelongsToBrand) {
            modelId = null;
        }

        var trimLevels = modelId == null ? List.<TrimLevel>of()
                : carService.getTrimLevelsByModel(modelId);
        boolean trimLevelBelongsToModel = trimLevels.stream()
                .anyMatch(trimLevel -> Integer.valueOf(trimLevel.getTrimLevelId())
                        .equals(car.getTrimLevelId()));
        if (!trimLevelBelongsToModel) {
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

        boolean modelBelongsToBrand = carService.getModelsByBrand(brandId).stream()
                .anyMatch(carModel -> carModel.getModelId() == modelId);
        boolean trimLevelBelongsToModel = car.getTrimLevelId() != null
                && carService.getTrimLevelsByModel(modelId).stream()
                .anyMatch(trimLevel -> Integer.valueOf(trimLevel.getTrimLevelId())
                        .equals(car.getTrimLevelId()));

        boolean carFieldsAreValid = car.getCarNumber() > 0
                && car.getFrameNumber() != null
                && !car.getFrameNumber().isBlank()
                && car.getSteelPrice() != null
                && car.getSteelPrice().signum() >= 0
                && car.getRegistrationFee() != null
                && car.getRegistrationFee().signum() >= 0
                && car.getCo2Emission() >= 0;

        if (!modelBelongsToBrand || !trimLevelBelongsToModel || !carFieldsAreValid) {
            model.addAttribute("brands", carService.getAllBrands());
            model.addAttribute("models", carService.getModelsByBrand(brandId));
            model.addAttribute("trimLevels", carService.getTrimLevelsByModel(modelId));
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
}
