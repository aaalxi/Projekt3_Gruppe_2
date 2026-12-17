package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.*;
import com.example.projekt3_gruppe_2.repository.LeasingAgreementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeasingAgreementServiceTest {
    @Mock
    CarService carService;
    @Mock
    CustomerService customerService;
    @Mock
    LeasingAgreementRepository leasingAgreementRepository;
    @Mock
    LocationService locationService;
    @InjectMocks
    LeasingAgreementService leasingAgreementService;
    //Mocking all classes and objects used in method, because this method was too long it has a lot of preconditions

    @Test
    void changeCarStatusToLeasedAgreement(){
        //Preconditions
        Customer customer = new Customer();
        customer.setCustomerId(1);


        //Location
        Location pickupLocation = new Location();
        Location dropoffLocation = new Location();
        pickupLocation.setLocationId(1);
        dropoffLocation.setLocationId(2);

        //Car
        Car car = new Car();
        car.setCarNumber(1);
        car.setFrameNumber("TEST");
        car.setStatus(CarStatus.LEASEABLE);

        //Leasing-agreement
        LeasingAgreement agreement = new LeasingAgreement();
        LocalDate date = LocalDate.now();
        agreement.setStartDate(date);
        agreement.setCustomerId(1);
        agreement.setPickupLocationId(1);
        agreement.setDropoffLocationId(2);

        //What we expect
        when(customerService.getCustomerById(1)).thenReturn(customer);

        when(locationService.getLocationById(1)).thenReturn(pickupLocation);
        when(locationService.getLocationById(2)).thenReturn(dropoffLocation);


        when(carService.getCarByFrameNumber(car.getFrameNumber())).thenReturn(car);
        when(carService.updateStatusIfLeasable("TEST", CarStatus.LEASED)).thenReturn(1);


        //Execute
        String result = leasingAgreementService.createLeasingAgreement(agreement, "TEST", 92);
        assertNull(result);
        verify(carService).updateStatusIfLeasable("TEST", CarStatus.LEASED );
    }
}