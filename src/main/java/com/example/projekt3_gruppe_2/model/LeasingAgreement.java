package com.example.projekt3_gruppe_2.model;

import java.math.BigDecimal;
import java.time.LocalDate;

//Mikkel
public class LeasingAgreement {
    private int agreementId;
    private String carFrameNumber;
    private int customerId;
    private boolean isLimited;
    private Location pickupLocation;
    private Location dropoffLocation;
    private BigDecimal price;
    private double maximumKilometers;
    private LocalDate startDate;
    private LocalDate endDate;

    public LeasingAgreement(int agreementId,
                            String carFrameNumber,
                            int customerId,
                            boolean isLimited,
                            Location pickupLocation,
                            Location dropoffLocation,
                            BigDecimal price,
                            double maximumKilometers,
                            LocalDate startDate,
                            LocalDate endDate) {
        this.agreementId = agreementId;
        this.carFrameNumber = carFrameNumber;
        this.customerId = customerId;
        this.isLimited = isLimited;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.price = price;
        this.maximumKilometers = maximumKilometers;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}

