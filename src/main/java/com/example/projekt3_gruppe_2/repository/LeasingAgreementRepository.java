package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class LeasingAgreementRepository {

    private final JdbcTemplate jdbcTemplate;

    private  RowMapper<LeasingAgreement> leasingAgreements = (rs, rowNum) ->
    new LeasingAgreement(rs.getInt("agreement_id"),
            rs.getString("frame_number"),
            rs.getInt("customer_id"),
            rs.getBoolean("is_limited"),
            rs.getInt("pickup_location_id"),
            rs.getInt("dropoff_location_id"),
            rs.getBigDecimal("price"),
            rs.getBigDecimal("maximum_kilometers").doubleValue(),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate()
    );

    public LeasingAgreementRepository (JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    public void createLeasingAgreement(LeasingAgreement leasingAgreement){
        String sql ="INSERT INTO LeasingAgreement (frame_number, customer_id, isLimited, price, maximum_kilometers," +
                "start_date, end_date, prepurchase_id, pickup_location_id, dropoff_location_id" +
                "VALUES ?, ?, ?, ?, ?, ?, ?, ?, ?, ?";

        jdbcTemplate.update(sql, leasingAgreement.getFrameNumber(), leasingAgreement.getCustomerId(),
                leasingAgreement.isLimited(), leasingAgreement.getPrice(), leasingAgreement.getMaximumKilometers(),
                leasingAgreement.getStartDate(), leasingAgreement.getEndDate(), leasingAgreement)
    }
}