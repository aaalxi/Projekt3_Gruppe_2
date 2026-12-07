package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;
import java.time.LocalDate;

//Mikkel
public class LeasingAgreement {
    private int agreementId;
    private String frameNumber;
    private int customerId;
    private boolean isLimited;
    private int pickupLocationId;
    private int dropoffLocationId;
    private BigDecimal price;

    private double maximumKilometers;
    private LocalDate startDate;
    private LocalDate endDate;

    public LeasingAgreement(int agreementId,
                            String frameNumber,
                            int customerId,
                            boolean isLimited,
                            int pickupLocationId,
                            int dropoffLocationId,
                            BigDecimal price,
                            double maximumKilometers,
                            LocalDate startDate,
                            LocalDate endDate) {
        this.agreementId = agreementId;
        this.frameNumber = frameNumber;
        this.customerId = customerId;
        this.isLimited = isLimited;
        this.pickupLocationId = pickupLocationId;
        this.dropoffLocationId = dropoffLocationId;
        this.price = price;
        this.maximumKilometers = maximumKilometers;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public int getAgreementId() {
        return agreementId;
    }

    public void setAgreementId(int agreementId) {
        this.agreementId = agreementId;
    }

    public String getFrameNumber() {
        return frameNumber;
    }

    public void setFrameNumber(String frameNumber) {
        this.frameNumber = frameNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public boolean isLimited() {
        return isLimited;
    }

    public void setLimited(boolean limited) {
        isLimited = limited;
    }

    public int getPickupLocationId() {
        return pickupLocationId;
    }

    public void setPickupLocationId(int pickupLocationId) {
        this.pickupLocationId = pickupLocationId;
    }

    public int getDropoffLocationId() {
        return dropoffLocationId;
    }

    public void setDropoffLocationId(int dropoffLocationId) {
        this.dropoffLocationId = dropoffLocationId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public double getMaximumKilometers() {
        return maximumKilometers;
    }

    public void setMaximumKilometers(double maximumKilometers) {
        this.maximumKilometers = maximumKilometers;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }




}

