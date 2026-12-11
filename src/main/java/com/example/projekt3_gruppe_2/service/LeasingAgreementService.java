package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import com.example.projekt3_gruppe_2.repository.LocationRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//jdbc template throws exceptions, needs to be handled
@Service
public class LeasingAgreementService {
    private final LeasingAgreementRepository leasingAgreementRepository;
    private final CarService carService;
    private final LocationRepository locationRepository;
    private final CustomerService customerService;


    public LeasingAgreementService(LeasingAgreementRepository leasingAgreementRepository,
                                   CarService carService,
                                   LocationRepository locationRepository,
                                   CustomerService customerService){
        this.leasingAgreementRepository=leasingAgreementRepository;
        this.carService=carService;
        this.locationRepository=locationRepository;
        this.customerService=customerService;
    }

    //Ava, if
    @Transactional
    public void createLeasingAgreement(LeasingAgreement agreement, Integer agreementDays){

        //Limited always 150 days
        if (agreement.isLimited()){          //Ava, limited is fixed and should not be changed
            agreement.setEndDate(agreement.getStartDate().plusDays(150));
        }
        else {                              //Ava, 90 is the minimum for unlimited can be extended
            if (agreementDays == null || agreementDays < 90 || agreementDays > 1095){
                throw new IllegalArgumentException("Agreement must be between 90 and 1095 days (36months)");
            }
            agreement.setEndDate(agreement.getStartDate().plusDays(agreementDays));
        }

        //Check if car is leasable
        Car car = carService.getCarByCarNumber(agreement.getCarNumber());
        if (car == null|| car.getStatus() != CarStatus.LEASEABLE){
            throw new IllegalArgumentException("Car not leasable!");
        }   //Ava, the exception stops the rest from running

        //Check locations
        Location pickup = locationRepository.getLocationById(agreement.getPickupLocationId());
        Location dropoff = locationRepository.getLocationById(agreement.getDropoffLocationId());
        if(pickup == null || dropoff == null){
            throw new IllegalArgumentException("Location does not exist");
        }
        if (pickup.isDS()){
            if(!dropoff.isFDM()){
                throw new IllegalArgumentException("DS pickup requires FDM dropoff");
            }
        } else if (!pickup.isDS() && !pickup.isFDM()){
            if(dropoff.isDS() || dropoff.isFDM()){
                throw new IllegalArgumentException("Own adress requires Bilabonnement adress for pickup and dropoff");
            }
        } else {
            throw new IllegalArgumentException("Invalid pickup location");
        }
        //Create first, update after
        leasingAgreementRepository.createLeasingAgreement(agreement);
        carService.updateStatus(car.getFrameNumber(), CarStatus.LEASED);

    }

    //Ava
    public void extendAgreement (int agreementId, LocalDate newEndDate){
        LeasingAgreement agreement = leasingAgreementRepository.getById(agreementId);
        //if statement denies limited
        if (agreement.isLimited()){
            throw new IllegalArgumentException("Leasing agreement type is: Limited");
        }

        if (leasingAgreementRepository.isClosed(agreementId)){
            throw new IllegalArgumentException("Agreement is closed");
        }

        //Maximum end date 5 months after start date
        LocalDate maxEndDate = agreement.getStartDate().plusMonths(5);

        if (!newEndDate.isAfter(agreement.getEndDate())){
            throw new IllegalArgumentException("New end date must be later!");
        }
        if (newEndDate.isAfter(maxEndDate)){
            throw new IllegalArgumentException("Maximum of 5 months!");
        }
        agreement.setEndDate(newEndDate);
        leasingAgreementRepository.updateEndDate(agreementId, newEndDate);
    }

    //Ava
    @Transactional
    public void endAgreement(int agreementId){
        LeasingAgreement agreement = leasingAgreementRepository.getById(agreementId);

        if (leasingAgreementRepository.isClosed(agreementId)){
            throw new IllegalArgumentException("Agreement already closed!");
        }
        Car car = carService.getCarByCarNumber(agreement.getCarNumber());
        carService.updateStatus(car.getFrameNumber(), CarStatus.MAINTENANCE);
        leasingAgreementRepository.endAgreement(agreementId); //this one sets isClosed to true
    }
    //Ava
    public List<LeasingAgreement> getActiveAgreements(){
        List<LeasingAgreement> activeLeasingAgreements = new ArrayList<>();
        for (LeasingAgreement l : leasingAgreementRepository.getAll()){
            if (!l.isClosed()){
                activeLeasingAgreements.add(l);
            }
        } return activeLeasingAgreements;
    }
    //Ava
    public Map<Integer, CarStatus> getCarStatusMap (){
        List<LeasingAgreement> list = leasingAgreementRepository.getAll();
        Map<Integer, CarStatus> carStatuses = new HashMap<>();
        for (int i=0; i<list.size(); i++){
            LeasingAgreement agreement = list.get(i);
            Car car = carService.getCarByCarNumber(agreement.getCarNumber());
            carStatuses.put(agreement.getAgreementId(), car.getStatus());
        }
        return carStatuses;
    }

    //HashMap of (key, value)
    public Map<Integer, String> getCustomerNameMap(){
        List<LeasingAgreement> agreements = leasingAgreementRepository.getAll();
        Map<Integer, String> customerNameMap = new HashMap<>();
        for (LeasingAgreement a : agreements){
            Customer customer = customerService.getCustomerById(a.getCustomerId());
            customerNameMap.put(a.getAgreementId(), customer.getName());
        }
        return customerNameMap;
    }

    //Ava
    public List<LeasingAgreement> getAllLeasingAgreements(){
        return leasingAgreementRepository.getAll();
    }

}