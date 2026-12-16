package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;
import java.util.List;

//Nicklas
public class LeasedCarsOverview {
    private final List<LeasingAgreement> agreements;
    private final int count;
    private final BigDecimal totalMonthlyIncome;

    //Nicklas
    public LeasedCarsOverview(List<LeasingAgreement> agreements, int count, BigDecimal totalMonthlyIncome) {
        this.agreements = agreements;
        this.count = count;
        this.totalMonthlyIncome = totalMonthlyIncome;
    }

    public List<LeasingAgreement> getAgreements() {
        return agreements;
    }

    public int getCount() {
        return count;
    }

    public BigDecimal getTotalMonthlyIncome() {
        return totalMonthlyIncome;
    }
}
