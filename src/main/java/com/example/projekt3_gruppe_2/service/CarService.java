package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Brand;
import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarModel;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;

    // Jesper - CarService bruger repositoryet til at hente og gemme biler.
    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // Jesper - Gemmer en bil via repositoryet.
    public void createCar(Car car) {
        carRepository.createCar(car);
    }

    // Jesper - Henter alle bilmærker til formularen.
    public List<Brand> getAllBrands() {
        return carRepository.getAllBrands();
    }

    // Jesper - Henter modeller for det valgte mærke.
    public List<CarModel> getModelsByBrand(int brandId) {
        return carRepository.getModelsByBrand(brandId);
    }

    // Jesper - Henter trimniveauer for den valgte model.
    public List<TrimLevel> getTrimLevelsByModel(int modelId) {
        return carRepository.getTrimLevelsByModel(modelId);
    }
}
