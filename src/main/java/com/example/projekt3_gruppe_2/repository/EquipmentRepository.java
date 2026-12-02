package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Equipment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class EquipmentRepository {

    @Autowired
    DataSource dataSource;

    // Nicklas - Henter alle Equipments fra databasen
    public List<Equipment> getAllEquipment() {
        String sql = "SELECT equipment_id, equipment_name FROM Equipment";
        List<Equipment> equipmentList = new ArrayList<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                equipmentList.add(new Equipment(
                        rs.getInt("equipment_id"),
                        rs.getString("equipment_name")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not get equipment", e);
        }
        return equipmentList;

    }
}
