package com.example.projekt3_gruppe_2.controller;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import com.example.projekt3_gruppe_2.service.AuthenticationService;
import com.example.projekt3_gruppe_2.service.CarService;
import com.example.projekt3_gruppe_2.service.ConditionReportService;
import com.example.projekt3_gruppe_2.service.LeasingAgreementService;
import com.example.projekt3_gruppe_2.service.PrePurchaseService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CarControllerShowCarUnitTest {

    private CarController carController;

    @Mock
    private Model model;

    @Mock
    private CarRepository carRepository;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private LeasingAgreementService leasingAgreementService;

    @Mock
    private PrePurchaseService prePurchaseService;

    @Mock
    private ConditionReportService conditionReportService;

    @BeforeEach
    void setUp() {
        CarService carService = new CarService(carRepository);
        carController = new CarController(carService, authenticationService, leasingAgreementService,
                prePurchaseService, conditionReportService);
    }

    @Test
    @DisplayName("showCarsHappyFlow()")
    void showCarsHappyFlow() {
        // Preconditions
        HttpSession session = mock(HttpSession.class);
        List<Car> cars = List.of(new Car());
        given(authenticationService.canEditCars(session)).willReturn(true);
        given(carRepository.getAllCars(null, null, null)).willReturn(cars);

        // Execution
        String result = carController.showCars(null, null, null, true, session, model);

        // Postconditions
        assertEquals("car/CarList", result);
        verify(model).addAttribute("cars", cars);
        verify(model).addAttribute("canEdit", true);
        verify(model).addAttribute("carLinkBase", "/cars/edit");
    }

    @Test
    @DisplayName("showCarDetailsHappyFlow()")
    void showCarDetailsHappyFlow() {
        // Preconditions
        String frameNumber = "FRAME-1";
        Car car = new Car();
        car.setCarNumber(1);
        HttpSession session = mock(HttpSession.class);
        given(carRepository.getCarByFrameNumber(frameNumber)).willReturn(car);

        // Execution
        String result = carController.carDetails(frameNumber, model, session);

        // Postconditions
        assertEquals("car/CarDetails", result);
        verify(model).addAttribute("car", car);
        verify(leasingAgreementService).getAgreementsByCarNumber(1);
        verify(prePurchaseService).getPrePurchaseByCarNumber(1);
        verify(conditionReportService).getReportByCarNumber(1);
    }

    @Test
    @DisplayName("showCarDetailsExceptionFlow()")
    void showCarDetailsExceptionFlow() {
        // Preconditions
        String frameNumber = "missing";
        HttpSession session = mock(HttpSession.class);
        given(carRepository.getCarByFrameNumber(frameNumber)).willReturn(null);

        // Execution
        String result = carController.carDetails(frameNumber, model, session);

        // Postconditions
        assertEquals("redirect:/cars", result);
        verifyNoInteractions(model);
    }
}
