package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

//jdbc template throws exceptions, needs to be handled
@Service
public class LeasingAgreementService {
    private final LeasingAgreementRepository leasingAgreementRepository;
    private final CarService carService;


    public LeasingAgreementService(LeasingAgreementRepository leasingAgreementRepository,
                                   CarService carService){
        this.leasingAgreementRepository=leasingAgreementRepository;
        this.carService=carService;
    }

    //Ava, both or nothing (..)
    @Transactional
    public int createLeasingAgreement(LeasingAgreement agreement){
        //Ava, finding agreement type and set end date
        if (agreement.isLimited()){          //Ava, limited is fixed and should not be changed
            agreement.setEndDate(agreement.getStartDate().plusDays(150));
        }
        else {                              //Ava, 120 is the minimum for unlimited can be extended
            agreement.setEndDate(agreement.getStartDate().plusDays(120));
        }
        //Ava, check if car is leasable
        String frameNumber = agreement.getFrameNumber();
        Car car = carService.getCarByFrameNumber(frameNumber);
        if (car.getStatus() != CarStatus.LEASEABLE){
            throw new IllegalArgumentException("Car not leasable!");
        }   //Ava, the exception stops the rest from running
        carService.updateStatus(frameNumber, CarStatus.LEASED);
        return leasingAgreementRepository.createLeasingAgreement(agreement);
        //Something with location is missing
    }

    //Ava
    public void extendAgreement (LeasingAgreement agreement){
        if (agreement.isLimited()){
            throw new IllegalArgumentException("Leasing agreement type is: Limited");
        }
        Car car = carService.getCarByFrameNumber(agreement.getFrameNumber());
    }


}