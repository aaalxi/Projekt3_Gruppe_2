package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import com.example.projekt3_gruppe_2.repository.PrePurchaseRepository;
import org.springframework.stereotype.Service;

@Service
public class PrePurchaseService {

    private final PrePurchaseRepository prePurchaseRepository;

    // Jesper - Modtager repositoryet, der gemmer og finder PrePurchase-aftaler.
    public PrePurchaseService(PrePurchaseRepository prePurchaseRepository) {
        this.prePurchaseRepository = prePurchaseRepository;
    }

    // Jesper - Validerer aftalen og sikrer, at bilen ikke allerede har en PrePurchase-aftale.
    public void createPrePurchaseAgreement(PrePurchaseAgreement agreement) {
        if (agreement == null) {
            throw new IllegalArgumentException("Pre-purchase agreement is required");
        }
        // Jesper - Pris og maksimum kilometer skal begge være større end nul.
        if (agreement.getPrice() == null || agreement.getPrice().signum() <= 0) {
            throw new IllegalArgumentException("Price must be a positive number");
        }
        if (agreement.getMaximumKilometers() <= 0) {
            throw new IllegalArgumentException("Maximum kilometers must be a positive number");
        }
        if (agreement.getCarNumber() <= 0) {
            throw new IllegalArgumentException("Car number must be positive");
        }
        // Jesper - Afvis oprettelsen, hvis bilen allerede har en PrePurchase-aftale.
        if (prePurchaseRepository.getPrePurchaseByCarNumber(agreement.getCarNumber()) != null) {
            throw new IllegalStateException("A pre-purchase agreement already exists for this car");
        }

        prePurchaseRepository.createPrePurchaseAgreement(agreement);
    }
}
