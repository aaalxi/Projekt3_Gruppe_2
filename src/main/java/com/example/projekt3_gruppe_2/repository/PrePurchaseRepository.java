package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class PrePurchaseRepository {

    @Autowired
    DataSource dataSource;

    public PrePurchaseRepository(DataSource dataSource) {this.dataSource = dataSource;}

    public void createPrePurchaseAgreement(PrePurchaseAgreement p) {
        String sql = "INSERT INTO PrePurchaseAgreement (frame_number, customer_id, price, maximum_kilometers, prepurchase_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getFrameNumber());
            ps.setInt(2, p.getCustomerId());
            ps.setBigDecimal(3, p.getPrice());
            ps.setDouble(4, p.getMaximumKilometers());
            ps.setInt(5, p.getPrepurchaseId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Could not create pre-purchase agreement", e);
        }
    }

    public PrePurchaseAgreement getPrePurchaseById(int id) {
        String sql = "SELECT * FROM PrePurchaseAgreement WHERE prepurchase_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                return mapRow(rs);
            }
            } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return null;
        }

        private PrePurchaseAgreement mapRow(ResultSet rs) throws SQLException {

        return new PrePurchaseAgreement(
                rs.getInt("prepurchase_id"),
                rs.getString("frame_number"),
                rs.getInt("customer_id"),
                rs.getDouble("price"),
                rs.getInt("maximum_kilometers")
        );
    }
}
