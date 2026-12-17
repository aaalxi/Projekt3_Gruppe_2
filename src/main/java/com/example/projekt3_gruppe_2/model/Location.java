package com.example.projekt3_gruppe_2.model;

//Mikkel
public class Location {
    private int locationId;
    private boolean isDS;
    private boolean isFDM;
    private int postalCode;
    private String townName;
    private String streetName;
    private String streetNumber;

    public Location() {
    }

    public Location(int locationId,
                    boolean isDS,
                    boolean isFDM,
                    int postalCode,
                    String townName,
                    String streetName,
                    String streetNumber) {
        this.locationId = locationId;
        this.isDS = isDS;
        this.isFDM = isFDM;
        this.postalCode = postalCode;
        this.townName = townName;
        this.streetName = streetName;
        this.streetNumber = streetNumber;
    }

    public int getLocationId() {
        return locationId;
    }

    public boolean isDS() {
        return isDS;
    }

    public boolean isFDM() {
        return isFDM;
    }

    public int getPostalCode() {
        return postalCode;
    }

    public String getTownName() {
        return townName;
    }

    public String getStreetName() {
        return streetName;
    }

    public String getStreetNumber() {
        return streetNumber;
    }

    public void setDS(boolean DS) {
        isDS = DS;
    }

    public void setFDM(boolean FDM) {
        isFDM = FDM;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public void setPostalCode(int postalCode) {
        this.postalCode = postalCode;
    }

    public void setTownName(String townName) {
        this.townName = townName;
    }

    public void setStreetName(String streetName) {
        this.streetName = streetName;
    }

    public void setStreetNumber(String streetNumber) {
        this.streetNumber = streetNumber;
    }
}