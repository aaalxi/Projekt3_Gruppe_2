package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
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

        //Check start date
        if(agreement.getStartDate()==null){
            return "Start date is required";
        }

        //Check agreement type, limited is fixed and can't be changed
        if (agreement.isLimited()){
            agreement.setEndDate(agreement.getStartDate().plusDays(150));
        } else {     //90 is the minimum for unlimited can be extended 1095 days = 36 months
            if(agreementDays == null ||agreementDays < 90 || agreementDays > 1095){
                return "Duration must be between 90 and 1095 days";
            }
            agreement.setEndDate(agreement.getStartDate().plusDays(agreementDays));
        }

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

    public LeasingAgreement getById(int agreementId){
        return leasingAgreementRepository.getById(agreementId);
    }

    public void updateLeasingAgreement(int agreementId, LeasingAgreement submitAgreement){
        LeasingAgreement existingAgreement = getById(agreementId);
        if (existingAgreement == null){
            throw new IllegalArgumentException("Agreement does not exist");
        }
        //Business logic is missing

        //Update fields that are editable
        existingAgreement.setLimited(submitAgreement.isLimited());
        existingAgreement.setPrice(submitAgreement.getPrice());
        existingAgreement.setStartDate(submitAgreement.getStartDate());
        existingAgreement.setEndDate(submitAgreement.getEndDate());
        existingAgreement.setMaximumKilometers(submitAgreement.getMaximumKilometers());
        existingAgreement.setPickupLocationId(submitAgreement.getPickupLocationId());
        existingAgreement.setDropoffLocationId(submitAgreement.getDropoffLocationId());
        leasingAgreementRepository.updateAgreement(existingAgreement);
    }
}