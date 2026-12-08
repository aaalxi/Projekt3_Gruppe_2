package com.example.projekt3_gruppe_2.repository;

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
            ps.setInt(5, p.getMaximumKilometers());
            ps.setInt(6, p.getCustomerId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Could not create pre-purchase agreement", e);
        }
    }

    public PrePurchaseAgreement getPrePurchaseById(int id) {
        String sql = "SELECT * FROM PrePurchase WHERE prepurchase_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPrePurchaseAgreement(rs);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not retrieve pre-purchase agreement", e);
        }

        return null;
    }

    // Jesper - Finder bilens PrePurchase-aftale, så service kan kontrollere dubletter.
    public PrePurchaseAgreement getPrePurchaseByCarNumber(int carNumber) {
        String sql = "SELECT * FROM PrePurchase WHERE car_number = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, carNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPrePurchaseAgreement(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not retrieve pre-purchase agreement for car", e);
        }

        return null;
    }

    // Jesper - Omdanner en database række til en PrePurchase-aftale og bevarer et eventuelt null-aftale-id.
    private PrePurchaseAgreement mapPrePurchaseAgreement(ResultSet rs) throws SQLException {
        int leasingAgreementId = rs.getInt("leasing_agreement_id");
        Integer nullableLeasingAgreementId = rs.wasNull() ? null : leasingAgreementId;
        return new PrePurchaseAgreement(
                rs.getInt("prepurchase_id"),
                rs.getInt("car_number"),
                nullableLeasingAgreementId,
                rs.getBigDecimal("price"),
                rs.getInt("maximum_kilometers"),
                rs.getInt("customer_id")
        );
    }
}