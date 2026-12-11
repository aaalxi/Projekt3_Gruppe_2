package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import com.example.projekt3_gruppe_2.repository.LocationRepository;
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
    public int createLeasingAgreement(LeasingAgreement agreement){
        //Ava, finding agreement type and setEndDate
        if (agreement.isLimited()){          //Ava, limited is fixed and should not be changed
            agreement.setEndDate(agreement.getStartDate().plusMonths(5));
        }
        else {                              //Ava, 120 is the minimum for unlimited can be extended
            agreement.setEndDate(agreement.getStartDate().plusMonths(3));
        }
        //Ava, check if car is leasable

        Car car = carService.getCarByCarNumber(agreement.getCarNumber());
        if (car.getStatus() != CarStatus.LEASEABLE){
            throw new IllegalArgumentException("Car not leasable!");
        }   //Ava, the exception stops the rest from running

        //Ava, check locations
        Location pickup = locationRepository.getLocationById(agreement.getPickupLocationId());

        if (pickup.isDS()){
            System.out.println("hej");
        }
        else{
            System.out.println();
            // Validate both adresses
            //create and save both locations
            //set ID's on agreement
        }
        //Ava, update carStatus and creating leasingAgreement
        carService.updateStatus(car.getFrameNumber(), CarStatus.LEASED);
        return leasingAgreementRepository.createLeasingAgreement(agreement);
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
    //Ava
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

    public List<Customer> getAllCustomers(){
        return customerService.getAllCustomers();
    }

    //Ava
    public List<LeasingAgreement> getAllLeasingAgreements(){
        return leasingAgreementRepository.getAll();
    }



}