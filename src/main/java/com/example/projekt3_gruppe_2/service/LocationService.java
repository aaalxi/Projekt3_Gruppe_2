package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Location;
import com.example.projekt3_gruppe_2.repository.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {
    private final LocationRepository locationRepository;


    public LocationService (LocationRepository locationRepository){
        this.locationRepository=locationRepository;
    }

    public List<Location> getAllDsLocations(){
        return locationRepository.getAllDsLocation();
    }

    public List<Location> getAllFdmLocations(){
        return locationRepository.getFdmAllLocation();
    }
    public Location getLocationById(int id){
        return locationRepository.getLocationById(id);
    }
    public List<Location> getAllRegularLocations(){
        return locationRepository.getAllRegularLocation();
    }

    public List<Location> getAll(){
        return locationRepository.getAll();
    }

    public void createLocation(Location location) {
        locationRepository.createLocation(location);
    }
}