
package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.ConditionReport;
import com.example.projekt3_gruppe_2.model.Damage;
import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
//WILLIAM ConditionReport findes ikke endnu, så udkommenteret
public class PriceCalculatorService {
    public BigDecimal calculateFinalPrePurchasePrice (PrePurchaseAgreement agreement,
                                                     ConditionReport report) {
        if (report == null) {
            return agreement.getPrice();
        }

        return agreement.getPrice().subtract(calculateFinalAdditionalFee(report));
    }

    public BigDecimal calculateFinalAdditionalFee(ConditionReport report) {
        //WILLIAM sørger for at excessKilometers aldrig er negativ
        int excessKilometers = report.getExcessKilometers();
        if (excessKilometers < 0) {
            excessKilometers = 0;
        }

        //WILLIAM kilometerFee = excessKilometers * 0.75 og det er nu BigDecimal
        BigDecimal kilometerFee = calculateKilometerFee(report);

        //WILLIAM damageFee = sum af damage.getPrice
        BigDecimal damageFee = BigDecimal.ZERO;
        for (Damage damage : report.getDamages()) {
            damageFee = damageFee.add(damage.getPrice());
        }
        return damageFee.add(kilometerFee);
    }

    public BigDecimal calculateKilometerFee (ConditionReport report) {
        int excessKilometers = report.getExcessKilometers();
        return BigDecimal.valueOf(excessKilometers).multiply(new BigDecimal("0.75"));
    }

    public BigDecimal getTotalDamagePrice(ConditionReport report) {
        BigDecimal total = BigDecimal.ZERO;
        for (Damage damage : report.getDamages()) {
            total = total.add(damage.getPrice());
        }
        return total;
    }
}
