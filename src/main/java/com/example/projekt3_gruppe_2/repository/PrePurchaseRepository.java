package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.PrePurchaseAgreement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PrePurchaseRepository {

    @Autowired
    DataSource dataSource;

    public PrePurchaseRepository(DataSource dataSource) {this.dataSource = dataSource;}

    public void createPrePurchaseAgreement(PrePurchaseAgreement p) {
        String sql = "INSERT INTO Prepurchase " +
                "(car_number, leasing_agreement_id, price, maximum_kilometers, customer_id) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getCarNumber());
            if (p.getLeasingAgreementId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, p.getLeasingAgreementId());
            }
            ps.setBigDecimal(3, p.getPrice());
            ps.setInt(4, p.getMaximumKilometers());
            ps.setInt(5, p.getCustomerId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Could not create pre-purchase agreement", e);
        }
    }

    public PrePurchaseAgreement getPrePurchaseById(int id) {
        String sql = "SELECT * FROM Prepurchase WHERE prepurchase_id = ?";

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

    public List<PrePurchaseAgreement> getAllPrePurchaseAgreements() {
        String sql = "SELECT * FROM Prepurchase ORDER BY prepurchase_id";
        List<PrePurchaseAgreement> agreements = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                agreements.add(mapPrePurchaseAgreement(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not retrieve pre-purchase agreements", e);
        }

        return agreements;
    }

    // Jesper - Finder bilens PrePurchase-aftale, så service kan kontrollere dubletter.
    public PrePurchaseAgreement getPrePurchaseByCarNumber(int carNumber) {
        String sql = "SELECT * FROM Prepurchase WHERE car_number = ?";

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