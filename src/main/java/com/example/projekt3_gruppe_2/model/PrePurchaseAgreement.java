package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;

//Mikkel

public class PrePurchaseAgreement {
    private int prePurchaseId;
    private int carNumber;
    private Integer leasingAgreementId;
    private BigDecimal price;
    private double maximumKilometers;
    private int customerId;

    public PrePurchaseAgreement(int prePurchaseId,
                                int carNumber,
                                Integer leasingAgreementId,
                                BigDecimal price,
                                double maximumKilometers,
                                int customerId) {
        this.prePurchaseId = prePurchaseId;
        this.carNumber = carNumber;
        this.leasingAgreementId = leasingAgreementId;
        this.price = price;
        this.maximumKilometers = maximumKilometers;
        this.customerId = customerId;
    }
    public int getPrePurchaseId() {
        return prePurchaseId;
    }

    public int getCarNumber() {
        return carNumber;
    }

    public Integer getLeasingAgreementId() {
        return leasingAgreementId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public double getMaximumKilometers() {
        return maximumKilometers;
    }

    public int getCustomerId() {
        return customerId;
    }
}
