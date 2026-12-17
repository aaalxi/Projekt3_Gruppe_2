package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LeasingAgreementService {
    private final LeasingAgreementRepository leasingAgreementRepository;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;
    PrePurchaseService prepurchaseService;


    public LeasingAgreementService(LeasingAgreementRepository leasingAgreementRepository,
                                   CarService carService,
                                   CustomerService customerService,
                                   LocationService locationService,
                                   PrePurchaseService prepurchaseService) {
        this.leasingAgreementRepository = leasingAgreementRepository;
        this.carService = carService;
        this.customerService = customerService;
        this.locationService = locationService;
        this.prepurchaseService = prepurchaseService;
    }

    //Ava, if
    @Transactional
    public String createLeasingAgreement(LeasingAgreement agreement,
                                         String frameNumber, Integer agreementDays) {
        //Check if customer exist, sending error to controller if not
        Customer customer = customerService.getCustomerById(agreement.getCustomerId());
        if (customer == null) {
            return "Customer does not exist";
        }

        //Check if car exists and is leasable
        Car car = carService.getCarByFrameNumber(frameNumber);
        if (car == null || car.getStatus() != CarStatus.LEASEABLE) {
            return "Car it not leasable";
        } //Connecting selected car to agreement
        agreement.setCarNumber(car.getCarNumber());

        //Check dates
        String dateError = validateAgreementDates(agreement, agreementDays);
        if (dateError != null) {
            return dateError;
        }
        //Check locations
        String locationError = validateLocations(agreement);
        if (locationError != null) {
            return locationError;
        }

        //Check prepurchaseId if set
        if (agreement.getPrepurchaseId() != null) {
            PrePurchaseAgreement prepurchase = prepurchaseService.getPrePurchaseById(agreement.getPrepurchaseId());
            if (prepurchase == null) {
                return "Prepurchase agreement does not exist";
            }  //Check if car matches
            if (prepurchase.getCarNumber() != car.getCarNumber()) {
                return "Prepurchase belongs to another car";
            }
            agreement.setMaximumKilometers(prepurchase.getMaximumKilometers());
        }


        //If this fails with runtimeE transactions rolls back
        int rowsUpdate = carService.updateStatusIfLeasable(car.getFrameNumber(), CarStatus.LEASED);
        if (rowsUpdate == 0) {
            return "Car is not available";
        }
        System.out.println("Rows updated: " + rowsUpdate);
        leasingAgreementRepository.createLeasingAgreement(agreement);
        return null;
    }

    // Ava, Check start and sets end date from agreement type, returns null if dates are valid
    private String validateAgreementDates(LeasingAgreement agreement, Integer agreementDays) {

        if (agreement.getStartDate() == null) {
            return "Start date is required";
        }
        if (agreement.isLimited()) {
            // Sets a limited agreement to 150 days fixed
            agreement.setEndDate(agreement.getStartDate().plusDays(150));

        } else {
            // Checks that an unlimited agreement has a valid duration
            if (agreementDays == null || agreementDays < 90 || agreementDays > 1095) {
                return "Duration for unlimited must be between 90 and 1095 days";
            }
            agreement.setEndDate(agreement.getStartDate().plusDays(agreementDays));
        }
        return null;
    }

    //Ava, Check locations returns null if locations are valid
    public String validateLocations(LeasingAgreement agreement) {
        Location pickupLocation = locationService.getLocationById(agreement.getPickupLocationId());
        Location dropoffLocation = locationService.getLocationById(agreement.getDropoffLocationId());

        if (pickupLocation == null || dropoffLocation == null) {
            return "Location does not exist";
        }
        //Check if DS
        if (pickupLocation.isDS()) {
            if (!dropoffLocation.isFDM()) {
                return "DS Pickup requires FDM Dropoff address";
            }
        } else if (pickupLocation.isFDM()) {
            if (!dropoffLocation.isDS()) {
                return "FDM Pickup requires DS Dropoff address";
            }
        } else {
            if (dropoffLocation.isFDM()) {
                return "Bilabonnement Pickup requires Bilabonnement Dropoff address";
            }
        }
        return null;
    }

    //Ava, transactional (only) important here if used with other repo call
    @Transactional
    public void updateLeasingAgreement(int agreementId,
                                       LeasingAgreement submitAgreement, Integer agreementDays) {
        LeasingAgreement existingAgreement = getById(agreementId);
        if (existingAgreement == null) {
            throw new IllegalArgumentException("Agreement does not exist");
        }
        //Update fields that are editable from submit form
        existingAgreement.setPrice(submitAgreement.getPrice());
        existingAgreement.setPickupLocationId(submitAgreement.getPickupLocationId());
        existingAgreement.setDropoffLocationId(submitAgreement.getDropoffLocationId());

        //Extend duration
        if (agreementDays != null) {
            if (existingAgreement.isLimited()) {
                throw new IllegalArgumentException("Limited agreements can't be extended");
            }
            if (agreementDays <= 0) {
                throw new IllegalArgumentException("Extension must be minimum of 1 day");
            }
            if (existingAgreement.getEndDate() == null) {
                throw new IllegalArgumentException("Agreement has no end date");
            }
            if (existingAgreement.getStartDate() == null) {
                throw new IllegalArgumentException("Agreement has no start date");
            }
            existingAgreement.setEndDate(existingAgreement.getEndDate().plusDays(agreementDays));
        }
        //Check locations
        String locationError = validateLocations(existingAgreement);
        if (locationError != null) {
            throw new IllegalArgumentException(locationError);
        }
        leasingAgreementRepository.updateAgreement(existingAgreement);
    }

    //Ava if one fails, both roll back
    @Transactional
    public void endAgreement(int agreementId) {
        LeasingAgreement agreement = getById(agreementId);

        if (agreement == null) {
            throw new IllegalArgumentException("Agreement does not exist");
        }
        if (agreement.isClosed()) {
            throw new IllegalArgumentException("Agreement already closed!");
        }

        //Check if end date has been reached, end date is after today
        if (agreement.getEndDate() == null ||
                agreement.getEndDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("End date has not been reached yet");
        }
        Car car = carService.getCarByCarNumber(agreement.getCarNumber());

        if (car == null) {
            throw new IllegalArgumentException("Car does not exist");
        }//End date has been reached
        leasingAgreementRepository.endAgreement(agreementId); //Sets isClosed to true
        carService.updateStatus(car.getFrameNumber(), CarStatus.MAINTENANCE);
    }

    //Ava, HashMap of (key, value) change this if using it !!!
    public Map<Integer, String> getCustomerNameMap(List<LeasingAgreement> agreements) {
        List<Integer> customerIds = new ArrayList<>();
        for (LeasingAgreement agreement : agreements) {
            customerIds.add(agreement.getCustomerId());
        }

        Map<Integer, String> customersById = new HashMap<>();
        for (Customer customer : customerService.getCustomersByIds(customerIds)) {
            customersById.put(customer.getCustomerId(), customer.getName());
        }

        Map<Integer, String> customerNameMap = new HashMap<>();
        for (LeasingAgreement agreement : agreements) {
            customerNameMap.put(agreement.getAgreementId(), customersById.get(agreement.getCustomerId())
            );
        }

        return customerNameMap;
    }

    //Nicklas
    public Map<Integer, Car> getCarMap(List<LeasingAgreement> agreements) {
        List<Integer> carNumbers = new ArrayList<>();
        for (LeasingAgreement agreement : agreements) {
            carNumbers.add(agreement.getCarNumber());
        }

        Map<Integer, Car> carsByCarNumber = new HashMap<>();
        for (Car car : carService.getCarsByCarNumbers(carNumbers)) {
            carsByCarNumber.put(car.getCarNumber(), car);
        }

        Map<Integer, Car> carMap = new HashMap<>();
        for (LeasingAgreement agreement : agreements) {
            carMap.put(agreement.getAgreementId(), carsByCarNumber.get(agreement.getCarNumber()));
        }
        return carMap;
    }

    // Nicklas
    public LeasedCarsOverview getLeasedCarsOverview() {
        List<LeasingAgreement> leased = leasingAgreementRepository.getActiveAgreements();

        BigDecimal totalMonthlyIncome = BigDecimal.ZERO;
        for (LeasingAgreement agreement : leased) {
            totalMonthlyIncome = totalMonthlyIncome.add(agreement.getPrice());
        }
        return new LeasedCarsOverview(leased, leased.size(), totalMonthlyIncome);
    }

    //Ava
    public LeasingAgreement getById(int agreementId) {
        return leasingAgreementRepository.getById(agreementId);
    }

    //Ava
    public List<LeasingAgreement> getAllLeasingAgreements() {
        return leasingAgreementRepository.getAll();
    }

    //Nicklas
    public List<LeasingAgreement> getActiveAgreements() {
        return leasingAgreementRepository.getActiveAgreements();
    }

    //Nicklas
    public LeasingAgreement getAgreementsByPrepurchaseId(int id) {
        return leasingAgreementRepository.getByPrepurchaseId(id);
    }

    //Jesper
    public LeasingAgreement getAgreementsByCarNumber(int carNumber) {
        return leasingAgreementRepository.getByCarNumber(carNumber);
    }

}