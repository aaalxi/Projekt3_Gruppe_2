package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.model.Location;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import com.example.projekt3_gruppe_2.repository.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

//jdbc template throws exceptions, needs to be handled
@Service
public class LeasingAgreementService {
    private final LeasingAgreementRepository leasingAgreementRepository;
    private final CarService carService;
    private final LocationRepository locationRepository;


    public LeasingAgreementService(LeasingAgreementRepository leasingAgreementRepository,
                                   CarService carService,
                                   LocationRepository locationRepository){
        this.leasingAgreementRepository=leasingAgreementRepository;
        this.carService=carService;
        this.locationRepository=locationRepository;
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
        Car car = carService.getCarByFrameNumber(agreement.getFrameNumber());
        if (car.getStatus() != CarStatus.LEASEABLE){
            throw new IllegalArgumentException("Car not leasable!");
        }   //Ava, the exception stops the rest from running

        //Ava, check locations
        Location pickup = locationRepository.getLocationById(agreement.getPickupLocationId());

        if (pickup.isDS()){
            System.out.println("s");
            //Pickup = DS Location,
            //Dropoff = FDM location
        }
        else{
            System.out.println();
            // Validate both adresses
            //create and save both locations
            //set ID's on agreement
        }
        //Ava, update carStatus and creating leasingAgreement
        carService.updateStatus(agreement.getFrameNumber(), CarStatus.LEASED);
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
        String frameNumber = agreement.getFrameNumber();
        carService.updateStatus(frameNumber, CarStatus.MAINTENANCE);
        leasingAgreementRepository.endAgreement(agreementId); //this one sets isClosed to true
    }


}