package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.User;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class UserRepository {

    private final DataSource dataSource;

    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void createUser(User user) {
        String sql = "INSERT INTO `User` (user_name, password_hashed, role) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getUserName());
            statement.setString(2, user.getPassword());
            statement.setString(3, user.getRole().name());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Creating user did not return a generated user ID.");
                }
                user.setUserId(generatedKeys.getInt(1));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not create user.", exception);
        }
    }

    public void deleteUser(int userId) {
        String sql = "DELETE FROM `User` WHERE user_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not delete user " + userId + ".", exception);
        }
    }

    public User getUserByUserName(String name) {
        String sql = "SELECT user_id, user_name, password_hashed, role FROM `User` WHERE user_name = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new NoSuchElementException("No user found with username " + name + ".");
                }
                return mapUser(resultSet);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve user " + name + ".", exception);
        }
    }

    public List<User> getAllUsers() {
        String sql = "SELECT user_id, user_name, password_hashed, role FROM `User` ORDER BY user_id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (resultSet.next()) {
                users.add(mapUser(resultSet));
            }
            return users;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve users.", exception);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("user_id"),
                resultSet.getString("user_name"),
                resultSet.getString("password_hashed"),
                User.Role.valueOf(resultSet.getString("role"))
        );
    }
}