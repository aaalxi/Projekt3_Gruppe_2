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
        String sql = "INSERT INTO PrePurchase " +
                "(prepurchase_id, car_number, leasing_agreement_id, price, maximum_kilometers, customer_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getPrePurchaseId());
            ps.setInt(2, p.getCarNumber());
            ps.setInt(3, p.getLeasingAgreementId());
            ps.setBigDecimal(4, p.getPrice());
            ps.setDouble(5, p.getMaximumKilometers());
            ps.setInt(6, p.getCustomerId());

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
                rs.getInt("car_number"),
                rs.getInt("leasing_agreement_id"),
                rs.getBigDecimal("price"),
                rs.getDouble("maximum_kilometers"),
                rs.getInt("customer_id")
        );
    }
}
