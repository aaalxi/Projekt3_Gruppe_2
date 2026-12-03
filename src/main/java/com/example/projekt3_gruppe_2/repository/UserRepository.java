package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


//Ava
@Repository
public class UserRepository {
    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> users = (rs, rowNum) ->
           new User(rs.getInt("user_id"),
                   rs.getString("user_name"),
                   rs.getString("password_hashed"),
                   Role.valueOf(rs.getString("role")));

    public UserRepository (DataSource dataSource, JdbcTemplate jdbctemplate){
        this.dataSource=dataSource;
        this.jdbcTemplate=jdbctemplate;
    }

    //Ava
    public User findByUsername(String username){
        String sql ="SELECT * FROM user WHERE user_name = ?";
        try{
            return jdbcTemplate.queryForObject(sql, users, username);
        }catch (EmptyResultDataAccessException e){
            System.out.println("User not found");
            return null;
        }
    }

    public void addUser (User user){
        String sql = " INSERT INTO Users (user_name, password_hashed, role)  " +
                "VALUES (?, ?, ?)";

        try(Connection connection = dataSource.getConnection();
            PreparedStatement stmt = connection.prepareStatement(sql)){

            stmt.setString(1, user.getUserName());
            stmt.setString(2, user.getPasswordHashed());
        }catch (SQLException e){ //THIS ONLY FOR TEST ENV. WILL BE CHANGED
            System.out.println("didn't save user, look in repo");
            e.printStackTrace();
        }
    }


}