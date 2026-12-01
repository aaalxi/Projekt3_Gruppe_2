package com.example.projekt3_gruppe_2.model;

import java.util.ArrayList;
import java.util.List;

public class TrimLevel {
    private int trimLevelId;
    private int modelId;
    private String trimLevelName;
    private List<Equipment> equipmentList = new ArrayList<>();

    public TrimLevel() {}

    public TrimLevel(int trimLevelId, String trimLevelName, int modelId) {
        this.trimLevelId = trimLevelId;
        this.trimLevelName = trimLevelName;
        this.modelId = modelId;
    }

    public int getTrimLevelId() {
        return trimLevelId;
    }

    public void setTrimLevelId(int trimLevelId) {
        this.trimLevelId = trimLevelId;
    }

    public int getModelId() {
        return modelId;
    }

    public void setModelId(int modelId) {
        this.modelId = modelId;
    }

    public String getTrimLevelName() {
        return trimLevelName;
    }

    public void setTrimLevelName(String trimLevelName) {
        this.trimLevelName = trimLevelName;
    }

    public List<Equipment> getEquipmentList() {
        return equipmentList;
    }

    public void setEquipmentList(List<Equipment> equipmentList) {
        this.equipmentList = equipmentList;
    }

}
