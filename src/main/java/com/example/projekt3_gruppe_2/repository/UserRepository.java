package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class UserRepository {

    @Autowired
    DataSource dataSource;

    //Ava
    @Autowired
    JdbcTemplate jdbcTemplate;

    //Ava ... some comment here
    private final RowMapper<User> users = (rs, rowNum) ->
            new User(rs.getInt("user_id"),
                    rs.getString("user_name"),
                    rs.getString("password_hashed"),
                    Role.valueOf(rs.getString("role")));
                        //AVA: .valueOf() CONVERTS STRING-VALUE ("ADMIN") TO JAVA ENUM

    public ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT user_id, user_name, password_hashed, role FROM User";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("user_id");
                String userName = rs.getString("user_name");
                String passwordHashed = rs.getString("password_hashed");
                Role role = Role.valueOf(rs.getString("role"));

                users.add(new User(id, userName, passwordHashed, role));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }


    // Nicklas
    public User getUserById(int id) {
        String sql = "SELECT user_id, user_name, password_hashed, role FROM User WHERE user_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("user_name"),
                        rs.getString("password_hashed"),
                        Role.valueOf(rs.getString("role")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not get user", e);
        }
    }

    // Nicklas
    public int countByRole(Role role) {
        String sql = "SELECT COUNT(*) FROM User WHERE role = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, role.name());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not count users", e);
        }
    }

    // Nicklas
    public void deleteUser(int userId) {
        String sql = "DELETE FROM User WHERE user_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete user", e);
        }
    }

    //AVA
    public void createUser(User user){
        String sql = " INSERT INTO User (user_name, password_hashed, role)  " +
                "VALUES (?, ?, ?)";         //AVA: THESE 3 VALUES ARE GIVEN AS ARGS IN .update()
        jdbcTemplate.update(sql,        //AVA: THE .update(), SINGLE UPDATE OPERATION, RETURNS NUMBERS OF ROWS AFFECTED
                user.getUsername(),
                user.getPassword(),
                user.getRole().name());
    }



    //AVA: THIS REQUIRES THERE'S NO IDENTICAL USER_NAME
    public User findByUsername(String username){
        String sql ="SELECT * FROM user WHERE user_name = ?";
        try{
            return jdbcTemplate.queryForObject(sql, users, username);
        }catch (EmptyResultDataAccessException e){      //SOME OTHER EXCEPTION HANDLING IS NEEDED
            System.out.println("User not found");
            return null;
        }
    }




}