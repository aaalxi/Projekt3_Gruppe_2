package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;

//Mikkel

public class PrePurchaseAgreement {
    private int prePurchaseId;
    private int leasingAgreementId;
    private BigDecimal price;
    private double maximumKilometers;
    private int customerId;

    public PrePurchaseAgreement(int prePurchaseId,
                                int leasingAgreementId,
                                BigDecimal price,
                                double maximumKilometers,
                                int customerId) {
        this.prePurchaseId = prePurchaseId;
        this.leasingAgreementId = leasingAgreementId;
        this.price = price;
        this.maximumKilometers = maximumKilometers;
        this.customerId = customerId;
    }
    public int getPrePurchaseId() {
        return prePurchaseId;
    }

    public int getLeasingAgreementId() {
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
