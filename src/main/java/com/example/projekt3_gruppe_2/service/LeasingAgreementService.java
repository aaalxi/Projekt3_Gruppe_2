package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.repository.EquipmentRepository;
import org.springframework.stereotype.Service;

@Service
public class LeasingAgreementService {
    private final EquipmentRepository repository;
    private final int limited = 150;
    private final int unlimited = 120;

    public LeasingAgreementService(EquipmentRepository repository){
        this.repository=repository;
    }

    public void isDS (){

    }

    public void extendAgreement(int agreementId){
    }
    public void createAgreement(){
    }

}