package com.example.projekt3_gruppe_2.model;
import java.math.BigDecimal;
//Mikkel
public class Car {
    private int carNumber;
    private String frameNumber;
    private String brand;
    private String model;
    private String trimLevel;
    private int trimlevelId;
    private BigDecimal steelPrice;
    private BigDecimal registrationFee;
    private double co2Emission;
    private CarStatus status;

    public Car(int carNumber,
               String frameNumber,
               String brand,
               String model,
               String trimLevel,
               int trimlevelId,
               BigDecimal steelPrice,
               BigDecimal registrationFee,
               double co2Emission,
               CarStatus status) {
        this.carNumber = carNumber;
        this.frameNumber = frameNumber;
        this.brand = brand;
        this.model = model;
        this.trimLevel = trimLevel;
        this.trimlevelId = trimlevelId;
        this.steelPrice = steelPrice;
        this.registrationFee = registrationFee;
        this.co2Emission = co2Emission;
        this.status = status;
    }
}
