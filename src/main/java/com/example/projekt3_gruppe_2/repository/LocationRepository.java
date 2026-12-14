package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class LocationRepository {

    @Autowired
    DataSource dataSource;

    private static final String LOCATION_SELECT = """
            SELECT l.location_id, l.isDS, l.isFDM, t.postal_code, t.town_name, s.street_name, l.street_number
            FROM Location l
            JOIN StreetName s ON l.street_id = s.street_id
            JOIN Town t ON s.town_id = t.town_id
            """;

    public LocationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void createLocation(Location location) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int townId = findOrCreateTown(connection, location);
                int streetId = findOrCreateStreet(connection, location.getStreetName(), townId);
                String sql = """
                        INSERT INTO Location (street_number, isDS, isFDM, street_id)
                        VALUES (?, ?, ?, ?)
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, location.getStreetNumber());
                    statement.setBoolean(2, location.isDS());
                    statement.setBoolean(3, location.isFDM());
                    statement.setInt(4, streetId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save location", exception);
        }
    }

    private int findOrCreateTown(Connection connection, Location location) throws SQLException {
        String postalCode = String.format("%04d", location.getPostalCode());
        String selectSql = "SELECT town_id FROM Town WHERE town_name = ? AND postal_code = ?";
        try (PreparedStatement statement = connection.prepareStatement(selectSql)) {
            statement.setString(1, location.getTownName().trim());
            statement.setString(2, postalCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("town_id");
                }
            }
        }

        String insertSql = "INSERT INTO Town (town_name, postal_code) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(insertSql,
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, location.getTownName().trim());
            statement.setString(2, postalCode);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not get the new town ID");
    }

    private int findOrCreateStreet(Connection connection, String streetName, int townId) throws SQLException {
        String selectSql = "SELECT street_id FROM StreetName WHERE street_name = ? AND town_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(selectSql)) {
            statement.setString(1, streetName.trim());
            statement.setInt(2, townId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("street_id");
                }
            }
        }

        String insertSql = "INSERT INTO StreetName (town_id, street_name) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(insertSql,
                PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, townId);
            statement.setString(2, streetName.trim());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Could not get the new street ID");
    }

    public Location getLocationById(int id) {
        String sql = LOCATION_SELECT + " WHERE l.location_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapLocation(resultSet) : null;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not get location", exception);
        }
    }

    public List<Location> getAllLocationByFlags(boolean isDS, boolean isFDM) {
        String sql = LOCATION_SELECT + " WHERE l.isDS = ? AND l.isFDM = ?";
        List<Location> locations = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, isDS);
            statement.setBoolean(2, isFDM);
            try (ResultSet resultSet = statement.executeQuery()) {

               while(resultSet.next()){
                   locations.add(mapLocation(resultSet));
               }
            }
            return locations;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not get location by branch flags", exception);
        }
    }


    public List<Location> getAllDsLocation() {
        return getAllLocationByFlags(true, false);
    }

    public List<Location> getFdmAllLocation() {
        return getAllLocationByFlags(false, true);
    }

    public List<Location> getAllRegularLocation() {
        return getAllLocationByFlags(false, false);
    }

    private Location mapLocation(ResultSet resultSet) throws SQLException {
        return new Location(
                resultSet.getInt("location_id"),
                resultSet.getBoolean("isDS"),
                resultSet.getBoolean("isFDM"),
                resultSet.getInt("postal_code"),
                resultSet.getString("town_name"),
                resultSet.getString("street_name"),
                resultSet.getString("street_number")
        );
    }
    public List<Location> getAll(){
        List<Location> locations = new ArrayList<>();
        try(Connection connection = dataSource.getConnection();
        PreparedStatement stmt = connection.prepareStatement(LOCATION_SELECT)){
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    locations.add(mapLocation(rs));
                }
            }
            return locations;
        } catch (SQLException e){
            throw new IllegalArgumentException("Could not get all locations", e);
        }
    }


}
