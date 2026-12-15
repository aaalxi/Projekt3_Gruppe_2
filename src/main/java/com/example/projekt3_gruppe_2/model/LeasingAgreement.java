package com.example.projekt3_gruppe_2.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

//Ava
public class LeasingAgreement {
    private int agreementId;
    private int carNumber;
    private Integer customerId;
    private boolean isLimited;
    private boolean isClosed;
    private BigDecimal price;
    private int maximumKilometers;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private Integer prepurchaseId;
    private Integer pickupLocationId;
    private Integer dropoffLocationId;

    public LeasingAgreement(){
    }
    //Ava
    public LeasingAgreement(       int agreementId,
                                   int carNumber,
                                   Integer customerId,
                                   boolean isLimited,
                                   boolean isClosed,
                                   BigDecimal price,
                                   int maximumKilometers,
                                   LocalDate startDate,
                                   LocalDate endDate,
                                   Integer prepurchaseId,
                                   Integer pickupLocationId,
                                   Integer dropoffLocationId) {
        this.agreementId = agreementId;
        this.carNumber = carNumber;
        this.customerId = customerId;
        this.isLimited = isLimited;
        this.isClosed=isClosed;
        this.price = price;
        this.maximumKilometers = maximumKilometers;
        this.startDate = startDate;
        this.endDate = endDate;
        this.prepurchaseId = prepurchaseId;
        this.pickupLocationId = pickupLocationId;
        this.dropoffLocationId = dropoffLocationId;
    }

    public int getAgreementId() {
        return agreementId;
    }

    public void setAgreementId(int agreementId) {
        this.agreementId = agreementId;
    }

    public int getCarNumber() {
        return carNumber;
    }

    public void setCarNumber(int carNumber) {
        this.carNumber = carNumber;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public boolean isLimited() {
        return isLimited;
    }
    //this why it's named *{limited} and not *{isLimited}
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

    public Integer getPrepurchaseId() {
        return prepurchaseId;
    }

    public void setPrepurchaseId(Integer prepurchaseId) {
        this.prepurchaseId = prepurchaseId;
    }

    public Integer getPickupLocationId() {
        return pickupLocationId;
    }

    public void setPickupLocationId(Integer pickupLocationId) {
        this.pickupLocationId = pickupLocationId;
    }

    public Integer getDropoffLocationId() {
        return dropoffLocationId;
    }

    public void setDropoffLocationId(Integer dropoffLocationId) {
        this.dropoffLocationId = dropoffLocationId;
    }

    public boolean isClosed() {
        return isClosed;
    }

    public void setClosed(boolean closed) {
        isClosed = closed;
    }
}

