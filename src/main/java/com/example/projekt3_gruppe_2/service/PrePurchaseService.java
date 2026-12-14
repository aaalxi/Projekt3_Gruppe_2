package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import com.example.projekt3_gruppe_2.repository.PrePurchaseRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PrePurchaseService {

    private final PrePurchaseRepository prePurchaseRepository;
    private final CarRepository carRepository;

    public PrePurchaseService(PrePurchaseRepository prePurchaseRepository, CarRepository carRepository) {
        this.prePurchaseRepository = prePurchaseRepository;
        this.carRepository = carRepository;
    }

    public void createPrePurchase(String frameNumber, int customerId, BigDecimal price, int maximumKilometers) {
        if (frameNumber == null || frameNumber.isBlank()) {
            throw new IllegalArgumentException("Frame number is required");
        }
        if (customerId <= 0) {
            throw new IllegalArgumentException("A customer is required");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Price must be zero or greater");
        }
        if (maximumKilometers <= 0) {
            throw new IllegalArgumentException("Maximum kilometers must be a positive number");
        }

        Car car = carRepository.getCarByFrameNumber(frameNumber);
        if (car == null || car.getCarNumber() == null) {
            throw new IllegalArgumentException("Car not found");
        }
        if (prePurchaseRepository.getPrePurchaseByCarNumber(car.getCarNumber()) != null) {
            throw new IllegalArgumentException("There already exist a pre-purchase agreement for this car");
        }

        prePurchaseRepository.createPrePurchaseAgreement(
                new PrePurchaseAgreement(0, car.getCarNumber(), price, maximumKilometers, customerId)
        );
    }

    public List<PrePurchaseAgreement> getAllPrePurchaseAgreements() {
        return prePurchaseRepository.getAllPrePurchaseAgreements();
    }

    public PrePurchaseAgreement getPrePurchaseById(int id) {
        return prePurchaseRepository.getPrePurchaseById(id);
    }

    public PrePurchaseAgreement getPrePurchaseByCarNumber(int carNumber) {
        return prePurchaseRepository.getPrePurchaseByCarNumber(carNumber);
    }

    public void createPrePurchaseAgreement(PrePurchaseAgreement agreement) {
        if (agreement == null) {
            throw new IllegalArgumentException("Pre-purchase agreement is required");
        }
        if (agreement.getPrice() == null || agreement.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Price must be zero or greater");
        }
        if (agreement.getMaximumKilometers() <= 0 || agreement.getCarNumber() <= 0) {
            throw new IllegalArgumentException("Maximum kilometers and car number must be positive");
        }
        if (prePurchaseRepository.getPrePurchaseByCarNumber(agreement.getCarNumber()) != null) {
            throw new IllegalArgumentException("There already exist a pre-purchase agreement for this car");
        }
        prePurchaseRepository.createPrePurchaseAgreement(agreement);
    }
}
