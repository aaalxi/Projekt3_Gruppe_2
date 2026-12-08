package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.LeasingAgreement;
import com.example.projekt3_gruppe_2.model.Location;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LeasingAgreementRepository {
    //Ava
    private final JdbcTemplate jdbcTemplate;

    //Ava, resultset holds result from db,rowNum is number on current row, RowMapper creates objects
    private final RowMapper<LeasingAgreement> leasingAgreementRowMapper = (rs, rowNum) ->
    new LeasingAgreement(rs.getInt("agreement_id"),
            rs.getString("frame_number"),
            rs.getInt("customer_id"),
            rs.getBoolean("is_limited"),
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
        String sql ="INSERT INTO LeasingAgreement (frame_number, customer_id, is_limited, price, maximum_kilometers," +
                "start_date, end_date, prepurchase_id, pickup_location_id, dropoff_location_id)" +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                leasingAgreement.getFrameNumber(),
                leasingAgreement.getCustomerId(),
                leasingAgreement.isLimited(),
                leasingAgreement.getPrice(),
                leasingAgreement.getMaximumKilometers(),
                leasingAgreement.getStartDate(),
                leasingAgreement.getEndDate(),
                leasingAgreement.getPrepurchase_id(),
                leasingAgreement.getPickupLocationId(),
                leasingAgreement.getDropoffLocationId());
    }

    //Ava method returns one object/one row
    public LeasingAgreement getById (int id){
        String sql = "SELECT * FROM LeasingAgreement WHERE agreement_id = ?";
        return jdbcTemplate.queryForObject(sql, leasingAgreementRowMapper, id);
    }

    //Ava
    public List<LeasingAgreement> getAll(){
        String sql = "SELECT * FROM LeasingAgreement";
        return jdbcTemplate.query(sql, leasingAgreementRowMapper);
    }
    //Ava
    public int updateAgreement (LeasingAgreement agreement){
        String sql ="UPDATE LeasingAgreement SET " +
                "frame_number = ?, " +
                "customer_id = ?, " +
                "is_limited = ?, " +
                "price = ?, " +
                "maximum_kilometers = ?, " +
                "start_date = ?, " +
                "end_date = ?, " +
                "prepurchase_id = ?, " +
                "pickup_location_id = ?," +
                "dropoff_location_id = ? " +
                "WHERE agreement_id = ?";
        return jdbcTemplate.update(sql, agreement.getFrameNumber(), agreement.getCustomerId(),
                agreement.isLimited(), agreement.getPrice(), agreement.getMaximumKilometers(),
                agreement.getStartDate(), agreement.getEndDate(), agreement.getPrepurchase_id(),
                agreement.getPickupLocationId(), agreement.getDropoffLocationId(), agreement.getAgreementId());
    }

}