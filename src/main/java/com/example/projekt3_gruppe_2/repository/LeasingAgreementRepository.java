package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class LeasingAgreementRepository {
    //Ava
    private final JdbcTemplate jdbcTemplate;

    //Ava, resultset holds result from db,rowNum is number on current row, RowMapper creates objects
    private final RowMapper<LeasingAgreement> leasingAgreementRowMapper = (rs, rowNum) ->
    new LeasingAgreement(rs.getInt("agreement_id"),
            rs.getInt("car_number"),
            rs.getInt("customer_id"),
            rs.getBoolean("is_limited"),
            rs.getBoolean("is_closed"),
            rs.getBigDecimal("price"),
            rs.getInt("maximum_kilometers"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            rs.getInt("prepurchase_id"),
            rs.getInt("pickup_location_id"),
            rs.getInt("dropoff_location_id")
    );

    //Ava, constructor injection
    public LeasingAgreementRepository (JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    //Ava, THE .UPDATE RETURNS NUMBERS OF ROWS AFFECTED
    public int createLeasingAgreement(LeasingAgreement leasingAgreement){
        String sql ="INSERT INTO LeasingAgreement (car_number, customer_id, is_limited, is_closed, price, maximum_kilometers," +
                "start_date, end_date, prepurchase_id, pickup_location_id, dropoff_location_id)" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                leasingAgreement.getCarNumber(),
                leasingAgreement.getCustomerId(),
                leasingAgreement.isLimited(),
                leasingAgreement.isClosed(),
                leasingAgreement.getPrice(),
                leasingAgreement.getMaximumKilometers(),
                leasingAgreement.getStartDate(),
                leasingAgreement.getEndDate(),
                leasingAgreement.getPrepurchase_id(),
                leasingAgreement.getPickupLocationId(),
                leasingAgreement.getDropoffLocationId());
    }

    //Ava method returns one object/one row
    public LeasingAgreement getById (int agreementId){
        String sql = "SELECT * FROM LeasingAgreement WHERE agreement_id = ?";
        return jdbcTemplate.queryForObject(sql, leasingAgreementRowMapper, agreementId);
    }

    //Ava
    public List<LeasingAgreement> getAll(){
        String sql = "SELECT * FROM LeasingAgreement";
        return jdbcTemplate.query(sql, leasingAgreementRowMapper);
    }

    public LeasingAgreement getByPrepurchaseId(int prepurchaseId) {
        String sql = "SELECT * FROM LeasingAgreement WHERE prepurchase_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, leasingAgreementRowMapper, prepurchaseId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    //Ava
    public int updateAgreement (LeasingAgreement agreement){
        String sql ="UPDATE LeasingAgreement SET " +
                "car_number = ?, " +
                "customer_id = ?, " +
                "is_limited = ?, " +
                "is_closed = ?, " +
                "price = ?, " +
                "maximum_kilometers = ?, " +
                "start_date = ?, " +
                "end_date = ?, " +
                "prepurchase_id = ?, " +
                "pickup_location_id = ?," +
                "dropoff_location_id = ? " +
                "WHERE agreement_id = ?";
        return jdbcTemplate.update(sql, agreement.getCarNumber(), agreement.getCustomerId(),
                agreement.isLimited(), agreement.isClosed(), agreement.getPrice(), agreement.getMaximumKilometers(),
                agreement.getStartDate(), agreement.getEndDate(), agreement.getPrepurchase_id(),
                agreement.getPickupLocationId(), agreement.getDropoffLocationId(), agreement.getAgreementId());
    }

    public int updateEndDate(int agreementId, LocalDate endDate){
        String sql="UPDATE Leasingagreement SET end_date = ?" +
                "WHERE agreement_id = ?";
        return jdbcTemplate.update(sql, endDate, agreementId);
    }

    public int endAgreement(int agreementId){
        String sql ="UPDATE LeasingAgreement SET is_closed = TRUE " +
                "WHERE agreementId = ?";
        return jdbcTemplate.update(sql, agreementId);
    }

    public boolean isClosed(int agreementId){
        String sql="SELECT is_closed FROM LeasingAgreement " +
                "WHERE agreement_id = ?";
        return jdbcTemplate.queryForObject(sql, Boolean.class);
    }


    // Nicklas
    public List<LeasingAgreement> getActiveAgreements(){
        String sql = "SELECT * FROM LeasingAgreement WHERE is_closed = FALSE";
        return jdbcTemplate.query(sql, leasingAgreementRowMapper);
    }

}