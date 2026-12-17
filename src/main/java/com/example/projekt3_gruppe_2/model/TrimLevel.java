package com.example.projekt3_gruppe_2.model;

import java.util.ArrayList;
import java.util.List;

//Nicklas
public class TrimLevel {
    private Integer trimLevelId;
    private Integer modelId;
    private String trimLevelName;
    private List<Equipment> equipmentList = new ArrayList<>();

    // Denne tomme constructor skal bruges senere for @ModelAttribute, i en controller ansvarlig for,
    // skabelse af et TrimLevel, da der der skal sendes en tom TrimLevel med til createTrimLevel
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

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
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

    public void setTrimLevelId(Integer trimLevelId) {
        this.trimLevelId = trimLevelId;
    }
}
