package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;

//Mikkel
public class PrePurchaseAgreement {
    private final int prePurchaseId;
    private final int carNumber;
    private final BigDecimal price;
    private final int maximumKilometers;
    private final int customerId;
    //vil råde til at sætte det op i rækkefølgen som står i DB
    public PrePurchaseAgreement(int prePurchaseId,
                                int carNumber,
                                BigDecimal price,
                                int maximumKilometers,
                                int customerId) {
        this.prePurchaseId = prePurchaseId;
        this.carNumber = carNumber;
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

    public BigDecimal getPrice() {
        return price;
    }

    public int getMaximumKilometers() {
        return maximumKilometers;
    }

    public int getCustomerId() {
        return customerId;
    }
}
