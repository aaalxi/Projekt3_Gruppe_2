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

    public int getExcessKilometers() {
        return excessKilometers;
    }

    public List<Damage> getDamages() {
        return damages;
    }

    public void setDamages(List<Damage> damages) {
        this.damages = damages;
    }
}
