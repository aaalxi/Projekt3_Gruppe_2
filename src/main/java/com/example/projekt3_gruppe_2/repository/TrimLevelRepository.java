package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Equipment;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TrimLevelRepository {

    @Autowired
    DataSource dataSource;


    // Nicklas - Gemmer et TrimLevel
    public void saveTrimLevel(TrimLevel t) {
        String sql = "INSERT INTO TrimLevel (model_id, trim_level_name) VALUES (?, ?)";
        String linkSql = "INSERT INTO TrimLevelEquipment (trim_level_id, equipment_id) VALUES (?, ?)";

        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false); // start transaction
            try {
                int newId;
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, t.getModelId());
                    ps.setString(2, t.getTrimLevelName());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        newId = keys.getInt(1);
                    }
                }
                t.setTrimLevelId(newId);

                // Nicklas - Kobler TrimLevel og valgte Equipments sammen, i TrimLevelEquipment.
                try (PreparedStatement ps = con.prepareStatement(linkSql)) {
                    for (Equipment e : t.getEquipmentList()) {
                        ps.setInt(1, newId);
                        ps.setInt(2, e.getEquipmentId());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                //DET HER GØR MAN IKKE TIL EKSAMEN > TRANSACTION
                con.commit();       //FEJLER VED HALV, >
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not save trim level", e);
        }
    }

    // Nicklas - Finder TrimLevel Med dets ID
    public TrimLevel getTrimLevelById(int trimLevelId) throws SQLException {
        String sql = "SELECT trim_level_id, model_id, trim_level_name from TrimLevel where trim_level_id = ?";

        try(Connection con = dataSource.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, trimLevelId);

            try(ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                TrimLevel t = new TrimLevel(rs.getInt("trim_level_id"),rs.getString("trim_level_name"),rs.getInt("model_id"));
                t.setEquipmentList(getEquipmentForTrimLevel(con, trimLevelId));
                return t;
            } catch (SQLException e) {
                throw new RuntimeException("Could not get trim level", e);
            }
        }
    }

    // Nicklas - Tager Connection som parameter, så den kan genbruge samme forbindelse som getTrimLevelByIdm,
    // i stedet for at åbne en ny.
    public List<Equipment> getEquipmentForTrimLevel(Connection con, int trimLevelId) throws SQLException {
        String sql = "SELECT e.equipment_id, e.equipment_name FROM Equipment e JOIN TrimLevelEquipment tle ON tle.equipment_id = e.equipment_id WHERE tle.trim_level_id = ?";
        List<Equipment> equipmentList = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, trimLevelId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    equipmentList.add(new Equipment(rs.getInt("equipment_id"),rs.getString("equipment_name")));
                }
            }
        }
        return equipmentList;
    }

    // Nicklas - Finder alle TrimLevels som er knyttet til et specifikt model
    public List<TrimLevel> getTrimLevelsByModelId(int modelId) {
        String sql = "SELECT trim_level_id, model_id, trim_level_name FROM TrimLevel WHERE model_id = ?";
        List<TrimLevel> trimLevels = new ArrayList<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, modelId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    trimLevels.add(new TrimLevel(
                            rs.getInt("trim_level_id"),
                            rs.getString("trim_level_name"),
                            rs.getInt("model_id")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not get trim levels", e);
        }
        return trimLevels;
    }
}

