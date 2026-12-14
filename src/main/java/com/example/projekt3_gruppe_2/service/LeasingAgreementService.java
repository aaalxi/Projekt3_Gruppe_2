package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//jdbc template throws exceptions, needs to be handled
@Service
public class LeasingAgreementService {
    private final LeasingAgreementRepository leasingAgreementRepository;
    private final CarService carService;
    private final CustomerService customerService;
    private final LocationService locationService;


    public LeasingAgreementService(LeasingAgreementRepository leasingAgreementRepository,
                                   CarService carService,
                                   CustomerService customerService,
                                   LocationService locationService){
        this.leasingAgreementRepository=leasingAgreementRepository;
        this.carService=carService;
        this.customerService=customerService;
        this.locationService=locationService;
    }

    //Ava, if
    @Transactional
    public String createLeasingAgreement(LeasingAgreement agreement,
                                       String frameNumber,
                                       Integer agreementDays){

        //Check if customer exist, sending error to controller if not
        Customer customer = customerService.getCustomerById(agreement.getCustomerId());
        if (customer == null){
            return "Customer does not exist";
        }

        //Check if car exists and is leasable
        Car car = carService.getCarByFrameNumber(frameNumber);
        if(car == null ||car.getStatus() != CarStatus.LEASEABLE){
            return "Car it not leasable";
        } //Connecting selected car to agreement
        agreement.setCarNumber(car.getCarNumber());

        //Check dates
        String dateError = validateAgreementDates(agreement, agreementDays);
        if(dateError!=null){
            return dateError;
        }

        //Check locations
        String locationError = validateLocations(agreement);

        if(locationError!=null){
            return locationError;
        }

        //If this fails with runtimeE transactions rolls back
        int rowsUpdate = carService.updateStatusIfLeasable(car.getFrameNumber(), CarStatus.LEASED);
        if (rowsUpdate == 0){
            return "Car is not available";
        }
        System.out.println("Rows updated: " + rowsUpdate);
        leasingAgreementRepository.createLeasingAgreement(agreement);
        return null;
    }


    //Ava
    public void extendAgreement (int agreementId, LocalDate newEndDate){
        LeasingAgreement agreement = getById(agreementId);

        if (agreement == null){
            throw new IllegalArgumentException("Agreement doesn't exist");
        }//Checks limited
        if (agreement.isLimited()){
            throw new IllegalArgumentException("Leasing agreement type is: Limited");
        }
        if (agreement.isClosed()){
            throw new IllegalArgumentException("Agreement is closed");
        }
        //Maximum end date 5 months after start date
        LocalDate maxEndDate = agreement.getStartDate().plusDays(1095);

        if (!newEndDate.isAfter(agreement.getEndDate())){
            throw new IllegalArgumentException("New end date must be later!");
        }
        if (newEndDate.isAfter(maxEndDate)){
            throw new IllegalArgumentException("Maximum of 36 months!");
        }
        leasingAgreementRepository.updateEndDate(agreementId, newEndDate);
    }

    public LeasingAgreement getLeasingByPrepurchaseId(int id){
        return leasingAgreementRepository.getByPrepurchaseId(id);
    }

    public LeasingAgreement getLeasingByCarNumber(int carNumber) {
        return leasingAgreementRepository.getLatestByCarNumber(carNumber);
    }

    //Ava
    @Transactional
    public void endAgreement(int agreementId){
        LeasingAgreement agreement = getById(agreementId);

        if(agreement == null){
            throw new IllegalArgumentException("Agreement does not exist");
        }
        if (agreement.isClosed()){
            throw new IllegalArgumentException("Agreement already closed!");
        }
        Car car = carService.getCarByCarNumber(agreement.getCarNumber());
        if (car == null){
            throw new IllegalArgumentException("Car does not exist");
        }
        leasingAgreementRepository.endAgreement(agreementId); //this one sets isClosed to true
        carService.updateStatus(car.getFrameNumber(), CarStatus.MAINTENANCE);
    }

    //Nicklas
    public List<LeasingAgreement> getActiveAgreements(){
        return leasingAgreementRepository.getActiveAgreements();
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

    //HashMap of (key, value)
    public Map<Integer, String> getCustomerNameMap(List <LeasingAgreement> agreements){
        Map<Integer, String> customerNameMap = new HashMap<>();

        for (LeasingAgreement agreement : agreements){
            Customer customer = customerService.getCustomerById(agreement.getCustomerId());
            customerNameMap.put(agreement.getAgreementId(), customer.getName());
        }
        return customerNameMap;
    }

    public Map<Integer, Car> getCarMap(List<LeasingAgreement> agreements) {
        Map<Integer, Car> carMap = new HashMap<>();

        for (LeasingAgreement agreement : agreements) {
            Car car = carService.getCarByCarNumber(agreement.getCarNumber());
            carMap.put(agreement.getAgreementId(), car);
        }
        return carMap;
    }

    //Ava
    public List<LeasingAgreement> getAllLeasingAgreements(){
        return leasingAgreementRepository.getAll();
    }

    public LeasingAgreement getLeasingAgreementById(int id) {
        return leasingAgreementRepository.getById(id);
    }
    public LeasingAgreement getById(int agreementId){
        return leasingAgreementRepository.getById(agreementId);
    }
    //transactional only important here if used with other queries after
    @Transactional
    public void updateLeasingAgreement(int agreementId,
                                       LeasingAgreement submitAgreement){

        LeasingAgreement existingAgreement = getById(agreementId);
        if (existingAgreement == null){
            throw new IllegalArgumentException("Agreement does not exist");
        }
        //Update fields that are editable
        existingAgreement.setPrice(submitAgreement.getPrice());
        existingAgreement.setEndDate(submitAgreement.getEndDate()); //using this to calculate extendDays
        existingAgreement.setMaximumKilometers(submitAgreement.getMaximumKilometers());
        existingAgreement.setPickupLocationId(submitAgreement.getPickupLocationId());
        existingAgreement.setDropoffLocationId(submitAgreement.getDropoffLocationId());

        Integer extendDays = null;

        if (!existingAgreement.isLimited()){
            if(existingAgreement.getEndDate()==null){
                throw new IllegalArgumentException("End date is required");
            } //Control of startDate before calculate ChronoUnit throws NullPointerException
            if(existingAgreement.getStartDate()==null){
                throw new IllegalArgumentException("Start date is required");
            }
            extendDays = (int) ChronoUnit.DAYS.between(existingAgreement.getStartDate(),
                    existingAgreement.getEndDate());
        }
        //Check dates
        String dateError = validateAgreementDates(existingAgreement, extendDays);

        if(dateError!=null){
            throw new IllegalArgumentException(dateError);
        }

        //Check locations
        String locationError = validateLocations(existingAgreement);
        if(locationError!=null){
            throw new IllegalArgumentException(locationError);
        }
        leasingAgreementRepository.updateAgreement(existingAgreement);
    }

    //returns null if locations are valid
    public String validateLocations(LeasingAgreement agreement){
        //Check locations
        Location pickupLocation = locationService.getLocationById(agreement.getPickupLocationId());
        Location dropoffLocation = locationService.getLocationById(agreement.getDropoffLocationId());

        if(pickupLocation == null || dropoffLocation == null){
            return "Location does not exist";
        }

        if(pickupLocation.isDS()){
            if(!dropoffLocation.isFDM()){
                return "DS Pickup requires FDM Dropoff adress";
            }

        } else {
            if(pickupLocation.isFDM()|| dropoffLocation.isDS() ||
                    dropoffLocation.isFDM()){
                return "Bilabonnement Pickup adress requires Bilabonnement Dropoff adress";
            }
        }
        return null;
    }

    //Returns null if validated
    private String validateAgreementDates(LeasingAgreement agreement,
                                          Integer extendDays){
        if(agreement.getStartDate()==null){
            return "start date is required";
        }
        if(agreement.isLimited()){
            LocalDate limitedEndDate = agreement.getStartDate().plusDays(150);
            if(!agreement.getEndDate().equals(limitedEndDate)){
                return "A limited agreement can't be changed from 150 days";
            }
            return null;
        }
        if (extendDays == null ||extendDays < 90 || extendDays > 1095){
            return "Duration must be between 90 and 1095 days for unlimited";
        }
        agreement.setEndDate(agreement.getStartDate().plusDays(extendDays));
        return null;
    }


}