package com.example.projekt3_gruppe_2.model;


import java.math.BigDecimal;
import java.time.LocalDate;

//Mikkel
public class LeasingAgreement {
    private int agreementId;
    private String frameNumber;
    private int customerId;
    private boolean isLimited;
    private boolean isClosed;
    private BigDecimal price;
    private int maximumKilometers;
    private LocalDate startDate;
    private LocalDate endDate;
    private int prepurchase_id;
    private int pickupLocationId;
    private int dropoffLocationId;



    public LeasingAgreement(       int agreementId,
                                   String frameNumber,
                                   int customerId,
                                   boolean isLimited,
                                   boolean isClosed,
                                   BigDecimal price,
                                   int maximumKilometers,
                                   LocalDate startDate,
                                   LocalDate endDate,
                                   int prepurchase_id,
                                   int pickupLocationId,
                                   int dropoffLocationId) {
        this.agreementId = agreementId;
        this.frameNumber = frameNumber;
        this.customerId = customerId;
        this.isLimited = isLimited;
        this.isClosed=isClosed;
        this.price = price;
        this.maximumKilometers = maximumKilometers;
        this.startDate = startDate;
        this.endDate = endDate;
        this.prepurchase_id = prepurchase_id;
        this.pickupLocationId = pickupLocationId;
        this.dropoffLocationId = dropoffLocationId;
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getMaximumKilometers() {
        return maximumKilometers;
    }

    public void setMaximumKilometers(int maximumKilometers) {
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

    public int getPrepurchase_id() {
        return prepurchase_id;
    }

    public void setPrepurchase_id(int prepurchase_id) {
        this.prepurchase_id = prepurchase_id;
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

    public boolean isClosed() {
        return isClosed;
    }

    public void setClosed(boolean closed) {
        isClosed = closed;
    }
}

