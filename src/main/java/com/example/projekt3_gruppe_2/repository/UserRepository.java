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
import java.util.List;

@Repository
public class UserRepository {
    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(DataSource dataSource, JdbcTemplate jdbcTemplate){
        this.dataSource=dataSource;
        this.jdbcTemplate=jdbcTemplate;
    }

    //Ava
    private final RowMapper<User> users = (rs, rowNum) ->
            new User(rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password_hashed"),
                    Role.valueOf(rs.getString("role")));
                        //AVA: .valueOf() CONVERTS STRING-VALUE ("ADMIN") TO JAVA ENUM

    //William - liste af User objects
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, password_hashed, role FROM User";

        try (Connection con = dataSource.getConnection();
             PreparedStatement statement = con.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(new User(
                        resultSet.getInt("user_id"),
                        resultSet.getString("username"),
                        resultSet.getString("password_hashed"),
                        Role.valueOf(resultSet.getString("role")))
                        //WILLIAM .valueOf() konvertering STRING-VALUE <=> ENUM
                );
            }
            return users;
        } catch (SQLException exception) {
            throw new IllegalStateException("Kunne ikke hente brugere", exception);
        }
    }


    // Nicklas
    public User getUserById(int id) {
        String sql = "SELECT user_id, username, password_hashed, role FROM User WHERE user_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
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

    //Ava
    public void createUser(User user){
        String sql = " INSERT INTO User (username, password_hashed, role)  " +
                "VALUES (?, ?, ?)";
        jdbcTemplate.update(sql,
                user.getUsername(),
                user.getPassword(),
                user.getRole().name());
    }

    //AVA: THIS REQUIRES THERE'S NO IDENTICAL USER_NAME
    public User findByUsername(String username){
        String sql ="SELECT * FROM user WHERE username = ?";
        try{
            return jdbcTemplate.queryForObject(sql, users, username);
        }catch (EmptyResultDataAccessException e){
            System.out.println("User not found");
            return null;
        }
    }

    public User getUserByReportId(int reportId) {
        String sql = """
            SELECT u.*
            FROM User u
            JOIN ConditionReport cr ON u.user_id = cr.user_id
            WHERE cr.report_id = ?
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, reportId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("user_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password_hashed"),
                            Role.valueOf(resultSet.getString("role"))
                    );
                }
                return null;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve user for condition report", exception);
        }
    }

}