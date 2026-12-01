package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Brand;
import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarModel;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class CarRepository {

    private final DataSource dataSource;

    public CarRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void createCar(Car car) {
        String sql = """
                INSERT INTO cars
                    (frame_number, trimLevel_id, steel_price, registration_fee, co2_emission, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, car.getFrameNumber());
            statement.setInt(2, car.getTrimLevelId());
            statement.setBigDecimal(3, car.getSteelPrice());
            statement.setBigDecimal(4, car.getRegistrationFee());
            statement.setDouble(5, car.getCo2Emission());
            if (car.getStatus() == null) {
                statement.setNull(6, java.sql.Types.VARCHAR);
            } else {
                statement.setString(6, car.getStatus().name());
            }
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save car.", exception);
        }
    }

    public List<Brand> getAllBrands() {
        String sql = "SELECT brand_id, brand_name FROM brands ORDER BY brand_name";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Brand> brands = new ArrayList<>();
            while (resultSet.next()) {
                brands.add(new Brand(
                        resultSet.getInt("brand_id"),
                        resultSet.getString("brand_name")
                ));
            }
            return brands;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve brands.", exception);
        }
    }

    public List<CarModel> getModelsByBrand(int brandId) {
        String sql = "SELECT model_id, brand_id, model_name FROM models "
                + "WHERE brand_id = ? ORDER BY model_name";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, brandId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<CarModel> models = new ArrayList<>();
                while (resultSet.next()) {
                    models.add(new CarModel(
                            resultSet.getInt("model_id"),
                            resultSet.getInt("brand_id"),
                            resultSet.getString("model_name")
                    ));
                }
                return models;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve models for brand " + brandId + ".", exception);
        }
    }

    public List<TrimLevel> getTrimLevelsByModel(int modelId) {
        String sql = "SELECT trimLevel_id, trimLevel_name, model_id FROM trim_levels "
                + "WHERE model_id = ? ORDER BY trimLevel_name";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, modelId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<TrimLevel> trimLevels = new ArrayList<>();
                while (resultSet.next()) {
                    trimLevels.add(new TrimLevel(
                            resultSet.getInt("trimLevel_id"),
                            resultSet.getString("trimLevel_name"),
                            resultSet.getInt("model_id")
                    ));
                }
                return trimLevels;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve trim levels for model " + modelId + ".", exception);
        }
    }

    public Car getCarByFrameNumber(String frameNumber) {
        String sql = """
                SELECT c.car_id, c.frame_number, b.brand_name, m.model_name,
                       tl.trimLevel_name, c.trimLevel_id, c.steel_price,
                       c.registration_fee, c.co2_emission, c.status
                FROM cars c
                JOIN trim_levels tl ON c.trimLevel_id = tl.trimLevel_id
                JOIN models m ON tl.model_id = m.model_id
                JOIN brands b ON m.brand_id = b.brand_id
                WHERE c.frame_number = ?
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, frameNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new NoSuchElementException("No car found for frame number " + frameNumber + ".");
                }
                return mapCar(resultSet);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not retrieve car with frame number " + frameNumber + ".",
                    exception
            );
        }
    }

    private Car mapCar(ResultSet resultSet) throws SQLException {
        String status = resultSet.getString("status");
        return new Car(
                resultSet.getInt("car_id"),
                resultSet.getString("frame_number"),
                resultSet.getString("brand_name"),
                resultSet.getString("model_name"),
                resultSet.getString("trimLevel_name"),
                resultSet.getInt("trimLevel_id"),
                resultSet.getBigDecimal("steel_price"),
                resultSet.getBigDecimal("registration_fee"),
                resultSet.getDouble("co2_emission"),
                status == null ? null : CarStatus.valueOf(status)
        );
    }
}
