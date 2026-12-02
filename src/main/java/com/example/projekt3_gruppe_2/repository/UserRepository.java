package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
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
    private DataSource dataSource;
    private JdbcTemplate jdbcTemplate;

    private RowMapper<User> users = (rs, rowNum) ->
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
        String sql ="SELECT * FROM user WHERE username = ?";
        try{ return jdbcTemplate.queryForObject(sql, users, username);
        }catch (org.springframework.dao.DataAccessException e){
            return null;
        }
    }

    public void addUser (User user){
        String sql = """
                INSERT INTO Users (user_name, password_hashed, role)
                VALUES (?, ?, ?)
                """;
        try(Connection connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql)){
            ps.executeUpdate();
        }catch (SQLException e){ //THIS ONLY FOR TEST ENV. WILL BE CHANGED
            System.out.println("didn't save user, look in repo");
            e.printStackTrace();
        }
    }

    public void getAll(){
    }

}