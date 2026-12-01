package com.example.projekt3_gruppe_2.model;

public class CarModel {
    private int modelId;
    private int brandId;
    private String modelName;

    public CarModel() {}

    public CarModel(int modelId, int brandId, String modelName) {
        this.modelId = modelId;
        this.brandId = brandId;
        this.modelName = modelName;
    }

    public int getModelId() {
        return modelId;
    }

    public void setModelId(int modelId) {
        this.modelId = modelId;
    }

    public int getBrandId() {
        return brandId;
    }

    public void setBrandId(int brandId) {
        this.brandId = brandId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}
