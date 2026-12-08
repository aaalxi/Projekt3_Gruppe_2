package com.example.projekt3_gruppe_2.model;

//Mikkel
public class Location {
    private int locationId;
    private boolean isDS;
    private int postalCode;
    private String streetName;
    private String streetNumber;

    public Location(int locationId,
                    boolean isDS,
                    int postalCode,
                    String streetName,
                    String streetNumber) {
        this.locationId = locationId;
        this.isDS = isDS;
        this.postalCode = postalCode;
        this.streetName = streetName;
        this.streetNumber = streetNumber;
    }

    public int getLocationId() {
        return locationId;
    }

    public boolean isDS() {
        return isDS;
    }

    public int getPostalCode() {
        return postalCode;
    }

    public String getStreetName() {
        return streetName;
    }

    public String getStreetNumber() {
        return streetNumber;
    }
}