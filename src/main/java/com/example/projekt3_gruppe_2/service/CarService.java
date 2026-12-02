package com.example.projekt3_gruppe_2.service;
import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import com.example.projekt3_gruppe_2.repository.CarRepository;
import com.example.projekt3_gruppe_2.repository.TrimLevelRepository;
import org.springframework.stereotype.Service;

//Mikkel

@Service
public class CarService{
    private final CarRepository carRepository;
    private final TrimLevelRepository trimLevelRepository;


    public CarService(CarRepository carRepository, TrimLevelRepository trimLevelRepository) {
        this.carRepository = carRepository;
        this.trimLevelRepository = trimLevelRepository;
    }

}
