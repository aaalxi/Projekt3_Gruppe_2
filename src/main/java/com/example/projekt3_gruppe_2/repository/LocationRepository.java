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

    // Jesper - Data source used for opening database connections.
    @Autowired
    DataSource dataSource;

    // Jesper - Reusable query for loading locations together with their town and street details.
    private static final String LOCATION_SELECT = """
            SELECT l.location_id, l.isDS, l.isFDM, t.postal_code, t.town_name, s.street_name, l.street_number
            FROM Location l
            JOIN StreetName s ON l.street_id = s.street_id
            JOIN Town t ON s.town_id = t.town_id
            """;

    // Jesper - Initializes the repository with the application's data source.
    public LocationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Jesper - Saves a location and creates its town and street records if they do not already exist.
    public void createLocation(Location location) {
        try (Connection connection = dataSource.getConnection()) {
            // Jesper - Disables automatic commits so the complete location insert can be rolled back together.
            connection.setAutoCommit(false);
            try {
                int townId = findOrCreateTown(connection, location);
                int streetId = findOrCreateStreet(connection, location.getStreetName(), townId);
                // Jesper - Inserts the location and links it to the existing or newly created street.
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
                // Jesper - Confirms the full transaction only after all database operations succeed.
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                // Jesper - Rolls back town, street, and location changes if one operation fails.
                connection.rollback();
                throw exception;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save location", exception);
        }
    }

    // Jesper - Finds a town by name and postal code, or inserts it and returns the generated ID.
    private int findOrCreateTown(Connection connection, Location location) throws SQLException {
        String postalCode = String.format("%04d", location.getPostalCode());
        String selectSql = "SELECT town_id FROM Town WHERE town_name = ? AND postal_code = ?";
        try (PreparedStatement statement = connection.prepareStatement(selectSql)) {
            // Jesper - Trims the town name before using it in the lookup.
            statement.setString(1, location.getTownName().trim());
            statement.setString(2, postalCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("town_id");
                }
            }
        }

        // Jesper - Creates the town if no matching record was found.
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

    // Jesper - Finds a street within a town, or inserts it and returns the generated ID.
    private int findOrCreateStreet(Connection connection, String streetName, int townId) throws SQLException {
        String selectSql = "SELECT street_id FROM StreetName WHERE street_name = ? AND town_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(selectSql)) {
            // Jesper - Trims the street name before performing the lookup.
            statement.setString(1, streetName.trim());
            statement.setInt(2, townId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("street_id");
                }
            }
        }

        // Jesper - Creates the street and associates it with the supplied town ID.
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

    // Jesper - Retrieves one location by its unique location ID.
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

    // Jesper - Retrieves every location that matches both branch flags.
    public List<Location> getAllLocationByFlags(boolean isDS, boolean isFDM) {
        String sql = LOCATION_SELECT + " WHERE l.isDS = ? AND l.isFDM = ?";
        List<Location> locations = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, isDS);
            statement.setBoolean(2, isFDM);
            try (ResultSet resultSet = statement.executeQuery()) {
               // Jesper - Maps each matching database row into a Location object.
               while(resultSet.next()){
                   locations.add(mapLocation(resultSet));
               }
            }
            return locations;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not get location by branch flags", exception);
        }
    }

    // Jesper - Returns locations marked as DS locations.
    public List<Location> getAllDsLocation() {
        return getAllLocationByFlags(true, false);
    }

    // Jesper - Returns locations marked as FDM locations.
    public List<Location> getFdmAllLocation() {
        return getAllLocationByFlags(false, true);
    }

    // Jesper - Returns locations that are neither DS nor FDM.
    public List<Location> getAllRegularLocation() {
        return getAllLocationByFlags(false, false);
    }

    // Jesper - Converts a database result row into a Location model object.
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

    // Jesper - Retrieves all locations from the database.
    public List<Location> getAll(){
        List<Location> locations = new ArrayList<>();
        try(Connection connection = dataSource.getConnection();
        PreparedStatement stmt = connection.prepareStatement(LOCATION_SELECT)){
            try(ResultSet rs = stmt.executeQuery()){
                // Jesper - Adds every returned row to the result list.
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
