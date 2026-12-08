package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;

import org.springframework.stereotype.Service;
//jdbc template throws exceptions, needs to be handled
@Service
public class LeasingAgreementService {
    private final LeasingAgreementRepository leasingAgreementRepository;


    public LeasingAgreementService(LeasingAgreementRepository leasingAgreementRepository){
        this.leasingAgreementRepository=leasingAgreementRepository;
    }

    //Ava
    public int createLeasingAgreement(LeasingAgreement agreement){
        //CHECK IF CAR IS LEASABLE
        return leasingAgreementRepository.createLeasingAgreement(agreement);
    }


}