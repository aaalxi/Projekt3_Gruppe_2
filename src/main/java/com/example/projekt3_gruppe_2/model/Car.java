package com.example.projekt3_gruppe_2.model;
import java.math.BigDecimal;
//Mikkel
public class Car {
    private Integer carNumber;
    private String frameNumber;
    private String brand;
    private String model;
    private String trimLevel;
    private Integer trimLevelId;
    private BigDecimal steelPrice;
    private BigDecimal registrationFee;
    private Double co2Emission;
    private CarStatus status;

    public Car() {
    }

    public Car(Integer carNumber,
               String frameNumber,
               String brand,
               String model,
               String trimLevel,
               Integer trimLevelId,
               BigDecimal steelPrice,
               BigDecimal registrationFee,
               Double co2Emission,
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

    public Integer getCarNumber() {
        return carNumber;
    }

    public void setCarNumber(Integer carNumber) {
        this.carNumber = carNumber;
    }

    public String getFrameNumber() {
        return frameNumber;
    }

    public void setFrameNumber(String frameNumber) {
        this.frameNumber = frameNumber;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getTrimLevel() {
        return trimLevel;
    }

    public void setTrimLevel(String trimLevel) {
        this.trimLevel = trimLevel;
    }

    public Integer getTrimLevelId() {
        return trimLevelId;
    }

    public void setTrimLevelId(Integer trimLevelId) {
        this.trimLevelId = trimLevelId;
    }

    public BigDecimal getSteelPrice() {
        return steelPrice;
    }

    public void setSteelPrice(BigDecimal steelPrice) {
        this.steelPrice = steelPrice;
    }

    public BigDecimal getRegistrationFee() {
        return registrationFee;
    }

    public void setRegistrationFee(BigDecimal registrationFee) {
        this.registrationFee = registrationFee;
    }

    public Double getCo2Emission() {
        return co2Emission;
    }

    public void setCo2Emission(Double co2Emission) {
        this.co2Emission = co2Emission;
    }

    public CarStatus getStatus() {
        return status;
    }

    public void setStatus(CarStatus status) {
        this.status = status;
    }
}
