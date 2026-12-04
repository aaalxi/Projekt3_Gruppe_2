package com.example.projekt3_gruppe_2.service;

import com.example.projekt3_gruppe_2.model.Equipment;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import com.example.projekt3_gruppe_2.repository.EquipmentRepository;
import com.example.projekt3_gruppe_2.repository.TrimLevelRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TrimLevelService {

    private final TrimLevelRepository trimLevelRepository;
    private final EquipmentRepository equipmentRepository;

    public TrimLevelService(TrimLevelRepository trimLevelRepository,
                            EquipmentRepository equipmentRepository) {
        this.trimLevelRepository = trimLevelRepository;
        this.equipmentRepository = equipmentRepository;
    }

    // Nicklas
    public void createTrimLevel(TrimLevel trimLevel, List<Integer> equipmentIds) {
        // 1. Navn er udfyldt
        if (trimLevel.getTrimLevelName() == null || trimLevel.getTrimLevelName().isBlank()) {
            throw new IllegalArgumentException("Trim level name is required");
        }
        String name =  trimLevel.getTrimLevelName().trim();
        trimLevel.setTrimLevelName(name);

        // 2.Model er valgt
        if (trimLevel.getModelId() == null || trimLevel.getModelId() <= 0) {
            throw new IllegalArgumentException("Model choice is required");
        }

        // 3. Navnet er unikt på under modellen
        if (nameExistsOnModel(trimLevel.getModelId(), name)) {
            throw new IllegalArgumentException("The Model already has a trim level with that name");
        }

        // 4. Mindst et Equipment valgt
        if (equipmentIds == null || equipmentIds.isEmpty()) {
            throw new IllegalArgumentException("Equipment choice is required");
        }

        // 5. Sikre at Equipment eksistere
        List<Equipment> selected = new ArrayList<>();
        for (Equipment e : equipmentRepository.getAllEquipment()) {
            if (equipmentIds.contains(e.getEquipmentId())) {
                selected.add(e);
            }
        }
        if (selected.size() != equipmentIds.size()) {
            throw new IllegalArgumentException("Ugyldigt udstyr valgt");
        }

        trimLevel.setEquipmentList(selected);

        trimLevelRepository.saveTrimLevel(trimLevel);
    }

    //Nicklas
    public List<TrimLevel> getAllTrimLevels(int modelId) {
        return trimLevelRepository.getTrimLevelsByModelId(modelId);
    }

    //Nicklas
    public List<Equipment> getAllEquipments() {
        return equipmentRepository.getAllEquipment();
    }

    //Nicklas
    private boolean nameExistsOnModel(int modelId, String name) {
        for (TrimLevel t : trimLevelRepository.getTrimLevelsByModelId(modelId)) {
            if (t.getTrimLevelName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
