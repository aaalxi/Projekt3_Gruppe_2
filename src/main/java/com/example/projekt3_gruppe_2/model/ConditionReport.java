package com.example.projekt3_gruppe_2.model;

import java.util.ArrayList;
import java.util.List;

// Jesper
public class ConditionReport {
    private int reportId;
    private int carNumber;
    private int kilometersDriven;
    private int excessKilometers;
    private List<Damage> damages = new ArrayList<>();

    public ConditionReport() {
    }

    public ConditionReport(int reportId, int carNumber, int kilometersDriven, int excessKilometers) {
        this.reportId = reportId;
        this.carNumber = carNumber;
        this.kilometersDriven = kilometersDriven;
        this.excessKilometers = excessKilometers;
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public int getCarNumber() {
        return carNumber;
    }

    public void setCarNumber(int carNumber) {
        this.carNumber = carNumber;
    }

    public int getKilometersDriven() {
        return kilometersDriven;
    }

    public void setKilometersDriven(int kilometersDriven) {
        this.kilometersDriven = kilometersDriven;
    }

    public int getExcessKilometers() {
        return excessKilometers;
    }

    public void setExcessKilometers(int excessKilometers) {
        this.excessKilometers = excessKilometers;
    }

    public List<Damage> getDamages() {
        return damages;
    }

    public void setDamages(List<Damage> damages) {
        this.damages = damages;
    }
}
