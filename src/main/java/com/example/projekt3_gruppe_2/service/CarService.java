package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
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
        if (car.getTrimLevelId() == null) {
            throw new IllegalArgumentException("Car should have a trim level");
        }
        carRepository.createCar(car);
    }

    public boolean containsModel(List<CarModel> models, Integer modelId) {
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

    public boolean containsTrimLevel(List<TrimLevel> trimLevels, Integer trimLevelId) {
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

    public boolean hasValidCarFields(Car car) {
        if (car.getCarNumber() == null || car.getCarNumber() <= 0) {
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
        return car.getCo2Emission() != null && car.getCo2Emission() >= 0;
    }

    //WILLIAM - Henter alle biler
    public List<Car> getAllCars(String brand, String model, CarStatus status) {
        return carRepository.getAllCars(brand, model, status);
    }

    // Henter alle biler, der er i maintenance.
    public List<Car> getCarsInMaintenance() {
        return carRepository.getAllCars(null, null, CarStatus.MAINTENANCE);
    }

    public List<Car> getSellableCars() {
        return carRepository.getAllCars(null, null, CarStatus.SELLABLE);
    }

    public List<Car> getSoldCars() {
        return carRepository.getAllCars(null, null, CarStatus.SOLD);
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

    public Car getCarByFrameNumber(String frameNumber) {
        return carRepository.getCarByFrameNumber(frameNumber);
    }

    public void updateStatus(String frameNumber, CarStatus carStatus) {
        carRepository.updateCarStatusByFrameNumber(frameNumber, carStatus);
    }

    public Car getCarByCarNumber(int carNumber){
        return carRepository.getCarByCarNumber(carNumber);
    }

    public int updateStatusIfLeasable(String frameNumber, CarStatus newStatus){
        return carRepository.updateStatusIfLeaseable(frameNumber, newStatus);
    }

    public List<Car> getCarsByCarNumbers(List<Integer> carNumbers) {
        return carRepository.getCarsByCarNumbers(carNumbers);
    }

}
