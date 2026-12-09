package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class LocationRepository {

    @Autowired
    DataSource dataSource;

    private static final String LOCATION_SELECT = """
            SELECT l.location_id, l.isDS, l.isFDM, t.postal_code, s.street_name, l.street_number
            FROM Location l
            JOIN StreetName s ON l.street_id = s.street_id
            JOIN Town t ON s.town_id = t.town_id
            """;

    public LocationRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void createLocation(Location location) {
        String sql = """
                INSERT INTO Location (location_id, street_number, isDS, isFDM, street_id)
                SELECT ?, ?, ?, ?, s.street_id
                FROM StreetName s
                JOIN Town t ON s.town_id = t.town_id
                WHERE s.street_name = ? AND t.postal_code = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, location.getLocationId());
            statement.setString(2, location.getStreetNumber());
            statement.setBoolean(3, location.isDS());
            statement.setBoolean(4, location.isFDM());
            statement.setString(5, location.getStreetName());
            statement.setString(6, String.format("%04d", location.getPostalCode()));

            int rowsInserted = statement.executeUpdate();
            if (rowsInserted != 1) {
                throw new IllegalStateException(
                        "Could not save location: expected one matching street, found " + rowsInserted);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save location", exception);
        }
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

    public Location getDsLocation() {
        return getLocationByFlags(true, false);
    }

    public Location getFdmLocation() {
        return getLocationByFlags(false, true);
    }

    public Location getRegularLocation() {
        return getLocationByFlags(false, false);
    }

    public Location getLocationByFlags(boolean isDS, boolean isFDM) {
        String sql = LOCATION_SELECT + " WHERE l.isDS = ? AND l.isFDM = ? LIMIT 1";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, isDS);
            statement.setBoolean(2, isFDM);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapLocation(resultSet) : null;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not get location by branch flags", exception);
        }
    }

    private Location mapLocation(ResultSet resultSet) throws SQLException {
        return new Location(
                resultSet.getInt("location_id"),
                resultSet.getBoolean("isDS"),
                resultSet.getBoolean("isFDM"),
                resultSet.getInt("postal_code"),
                resultSet.getString("street_name"),
                resultSet.getString("street_number")
        );
    }
}
