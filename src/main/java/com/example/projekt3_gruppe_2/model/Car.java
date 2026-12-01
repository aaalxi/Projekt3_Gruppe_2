package com.example.projekt3_gruppe_2.model;
import java.math.BigDecimal;

public class Car {
    private int carNumber;
    private String frameNumber;
    private String brand;
    private String model;
    private String trimLevel;
    private int trimLevelId;
    private BigDecimal steelPrice;
    private BigDecimal registrationFee;
    private double co2Emission;
    private CarStatus status;

    public Car(int carNumber,
               String frameNumber,
               String brand,
               String model,
               String trimLevel,
               int trimLevelId,
               BigDecimal steelPrice,
               BigDecimal registrationFee,
               double co2Emission,
               CarStatus status) {
        this.carNumber = carNumber;
        this.frameNumber = frameNumber;
        this.brand = brand;
        this.model = model;
        this.trimLevel = trimLevel;
        this.trimLevelId = trimLevelId;
        this.steelPrice = steelPrice;
        this.registrationFee = registrationFee;
        this.co2Emission = co2Emission;
        this.status = status;
    }

    public int getCarNumber() {
        return carNumber;
    }

    public String getFrameNumber() {
        return frameNumber;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public String getTrimLevel() {
        return trimLevel;
    }

    public int getTrimLevelId() {
        return trimLevelId;
    }

    public BigDecimal getSteelPrice() {
        return steelPrice;
    }

    public BigDecimal getRegistrationFee() {
        return registrationFee;
    }

    public double getCo2Emission() {
        return co2Emission;
    }

    public CarStatus getStatus() {
        return status;
    }
}
