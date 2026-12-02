package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Role;
import com.example.projekt3_gruppe_2.model.User;
import org.springframework.beans.factory.annotation.Autowired;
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
    public void getAll(){

    }

}