package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;

//Mikkel

public class PrePurchaseAgreement {
    private int prePurchaseId;
    private int leasingAgreementId;
    private BigDecimal price;
    private double maximumKilometers;
    private int customerId;
    //vil råde til at sætte det op i rækkefølgen som står i DB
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
}
