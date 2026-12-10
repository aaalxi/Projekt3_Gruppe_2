/*
package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PriceCalculatorService {

    //WILLIAM ConditionReport findes ikke endnu, så udkommenteret
    public BigDecimal calculateFinalPricePrePurchase (PrePurchaseAgreement agreement,
                                                     ConditionReport report) {

        //WILLIAM sørger for at excessKilometers aldrig er negativ
        int excessKilometers = report.getExcessKilometers();
        if (excessKilometers < 0) {
            excessKilometers = 0;
        }

        //WILLIAM kilometerDiscount = excessKilometers * 0.75
        BigDecimal kilometerDiscount = BigDecimal.valueOf(excessKilometers).multiply(new BigDecimal("0.75"));

        //WILLIAM damageDiscount = sum af damage.getPrice
        BigDecimal damageDiscount = BigDecimal.ZERO;
        for (Damage damage : report.getDamages()) {
            damageDiscount = damageDiscount.add(damage.getPrice());
        }

        return agreement.getPrice().subtract(kilometerDiscount).subtract(damageDiscount);

    }
}
*/