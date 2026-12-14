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
            rs.getObject("customer_id", Integer.class),
            rs.getBoolean("is_limited"),
            rs.getBoolean("is_closed"),
            rs.getBigDecimal("price"),
            rs.getInt("maximum_kilometers"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            rs.getObject("prepurchase_id", Integer.class),
            rs.getObject("pickup_location_id", Integer.class),
            rs.getObject("dropoff_location_id", Integer.class)
    );

    //Ava, constructor injection
    public LeasingAgreementRepository (JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    //Ava, THE .UPDATE RETURNS NUMBERS OF ROWS AFFECTED
    public void createLeasingAgreement(LeasingAgreement leasingAgreement){
        String sql ="INSERT INTO LeasingAgreement (car_number, customer_id, is_limited, is_closed, price, maximum_kilometers," +
                "start_date, end_date, prepurchase_id, pickup_location_id, dropoff_location_id)" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
         jdbcTemplate.update(sql,
                leasingAgreement.getCarNumber(),
                leasingAgreement.getCustomerId(),
                leasingAgreement.isLimited(),
                leasingAgreement.isClosed(),
                leasingAgreement.getPrice(),
                leasingAgreement.getMaximumKilometers(),
                leasingAgreement.getStartDate(),
                leasingAgreement.getEndDate(),
                leasingAgreement.getPrepurchaseId(),
                leasingAgreement.getPickupLocationId(),
                leasingAgreement.getDropoffLocationId());
    }

    //Ava method returns one object/one row
    public LeasingAgreement getById (int agreementId){
        String sql = "SELECT * FROM LeasingAgreement WHERE agreement_id = ?";
        try{
            return jdbcTemplate.queryForObject(sql, leasingAgreementRowMapper, agreementId);
        }catch (EmptyResultDataAccessException e){
            return null;
        }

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

    public LeasingAgreement getLatestByCarNumber(int carNumber) {
        String sql = "SELECT * FROM LeasingAgreement WHERE car_number = ? ORDER BY agreement_id DESC LIMIT 1";
        try {
            return jdbcTemplate.queryForObject(sql, leasingAgreementRowMapper, carNumber);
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
                agreement.getStartDate(), agreement.getEndDate(), agreement.getPrepurchaseId(),
                agreement.getPickupLocationId(), agreement.getDropoffLocationId(), agreement.getAgreementId());
    }

    public void updateEndDate(int agreementId, LocalDate endDate){
        String sql="UPDATE Leasingagreement SET end_date = ? " +
                "WHERE agreement_id = ?";
        jdbcTemplate.update(sql, endDate, agreementId);
    }

    public void endAgreement(int agreementId){
        String sql ="UPDATE LeasingAgreement SET is_closed = TRUE " +
                "WHERE agreement_id = ?";
        jdbcTemplate.update(sql, agreementId);
    }

    // Nicklas
    public List<LeasingAgreement> getActiveAgreements(){
        String sql = "SELECT * FROM LeasingAgreement WHERE is_closed = FALSE";
        return jdbcTemplate.query(sql, leasingAgreementRowMapper);
    }

}