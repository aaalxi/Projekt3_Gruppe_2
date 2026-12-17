package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.Brand;
import com.example.projekt3_gruppe_2.model.Car;
import com.example.projekt3_gruppe_2.model.CarModel;
import com.example.projekt3_gruppe_2.model.CarStatus;
import com.example.projekt3_gruppe_2.model.TrimLevel;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CarRepository {
    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    // Jesper - DataSource opretter en databaseforbindelse til hver repository-operation.
    public CarRepository(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate=jdbcTemplate;
    }

    // Jesper - Gemmer bilens trimniveau-id; brand og model gemmes ikke direkte på bilen.
    public void createCar(Car car) {
        String sql = """
                INSERT INTO car (
                    car_number, trim_level_id, frame_number, steel_price,
                    registration_fee, co2_emission, status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, car.getCarNumber());
            statement.setInt(2, car.getTrimLevelId());
            statement.setString(3, car.getFrameNumber());
            statement.setBigDecimal(4, car.getSteelPrice());
            statement.setBigDecimal(5, car.getRegistrationFee());
            statement.setDouble(6, car.getCo2Emission());
            statement.setString(7, car.getStatus().name());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save car", exception);
        }
    }

    // Jesper - Henter alle bilmærker sorteret efter navn.
    public List<Brand> getAllBrands() {
        String sql = "SELECT brand_id, brand_name FROM brand ORDER BY brand_name";
        List<Brand> brands = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                brands.add(new Brand(
                        resultSet.getInt("brand_id"),
                        resultSet.getString("brand_name")
                ));
            }
            return brands;
        } catch (SQLException exception) {
            throw new IllegalStateException("Couldn't get car models", exception);
        }
    }

    // Jesper - Henter modellerne, der hører til det angivne bilmærke.
    public List<CarModel> getModelsByBrand(int brandId) {
        String sql = """
                SELECT model_id, brand_id, model_name
                FROM carmodel
                WHERE brand_id = ?
                ORDER BY model_name
                """;
        List<CarModel> models = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, brandId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    models.add(new CarModel(
                            resultSet.getInt("model_id"),
                            resultSet.getInt("brand_id"),
                            resultSet.getString("model_name")
                    ));
                }
            }
            return models;
        } catch (SQLException exception) {
            throw new IllegalStateException("Couldn't retrieve models for the car brand", exception);
        }
    }

    // Jesper - Henter udstyrsniveauerne, der hører til den angivne model.
    public List<TrimLevel> getTrimLevelsByModel(int modelId) {
        String sql = """
                SELECT trim_level_id, trim_level_name, model_id
                FROM trimlevel
                WHERE model_id = ?
                ORDER BY trim_level_name
                """;
        List<TrimLevel> trimLevels = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, modelId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    trimLevels.add(new TrimLevel(
                            resultSet.getInt("trim_level_id"),
                            resultSet.getString("trim_level_name"),
                            resultSet.getInt("model_id")
                    ));
                }
            }
            return trimLevels;
        } catch (SQLException exception) {
            throw new IllegalStateException("Couldn't retrieve trim level for the model", exception);
        }
    }

    // Jesper - Finder en bil på stelnummer og henter samtidig dens trimniveau, model og mærke.
    public Car getCarByFrameNumber(String frameNumber) {
        String sql = """
                SELECT c.car_number, c.frame_number, c.trim_level_id,
                       c.steel_price, c.registration_fee, c.co2_emission, c.status,
                       tl.trim_level_name, cm.model_name, b.brand_name
                FROM car c
                JOIN trimlevel tl ON c.trim_level_id = tl.trim_level_id
                JOIN carmodel cm ON tl.model_id = cm.model_id
                JOIN brand b ON cm.brand_id = b.brand_id
                WHERE c.frame_number = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, frameNumber);
            return getCar(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("Couldn't retrieve car with that frame number", exception);
        }
    }

    //WILLIAM - Henter biler, hvor du kan filtrere efter brand, model og status
    //WILLIAM - ? bliver sat i statement.setString
    //WILLIAM - I hvert ? par tjekker første ? for null (filter ignoreres), sekundær ? tjekker match
    public List<Car> getAllCars(String brand, String model, CarStatus status) {
        String sql = """
                SELECT c.car_number, c.frame_number, c.trim_level_id,
                c.steel_price, c.registration_fee, c.co2_emission,
                c.status, tl.trim_level_name, cm.model_name, b.brand_name
                FROM Car c
                JOIN TrimLevel tl ON c.trim_level_id = tl.trim_level_id
                JOIN CarModel cm ON tl.model_id = cm.model_id
                JOIN Brand b ON cm.brand_id = b.brand_id
                WHERE (? IS NULL OR b.brand_name = ?)
                AND (? IS NULL OR cm.model_name = ?)
                AND (? IS NULL OR c.status = ?)
                ORDER BY c.car_number
                """;

        //WILLIAM - Tom string bliver til null
        //Hvis ikke null (eller tom) er String (x)Value = (x)
        //Enum bliver til String og null er null
        String brandValue = (brand == null || brand.isBlank()) ? null : brand;
        String modelValue = (model == null || model.isBlank()) ? null : model;
        String statusValue = (status == null) ? null : status.name();

        List<Car> cars = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, brandValue);
            statement.setString(2, brandValue);
            statement.setString(3, modelValue);
            statement.setString(4, modelValue);
            statement.setString(5, statusValue);
            statement.setString(6, statusValue);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    cars.add(new Car(
                                    resultSet.getInt("car_number"),
                                    resultSet.getString("frame_number"),
                                    resultSet.getString("brand_name"),
                                    resultSet.getString("model_name"),
                                    resultSet.getString("trim_level_name"),
                                    resultSet.getInt("trim_level_id"),
                                    resultSet.getBigDecimal("steel_price"),
                                    resultSet.getBigDecimal("registration_fee"),
                                    resultSet.getDouble("co2_emission"),
                                    CarStatus.valueOf(resultSet.getString("status")))
                            //WILLIAM .valueOf() konvertering fra database STRING-VALUE --> ENUM
                    );
                }
            }
            return cars;
        } catch (SQLException exception) {
            throw new IllegalStateException("Couldn't retrieve cars", exception);
        }
    }

    //Ava: this method need to use same JdbcTemplate as LeasingAgreement,
    // to avoid locking (transactional (jdbc) / connection (datasource)) in createAgreement (service)
    public void updateCarStatusByFrameNumber(String frameNumber, CarStatus status) {
        String sql = "UPDATE Car SET status = ? WHERE frame_number = ?";
        jdbcTemplate.update(sql,  status.name(), frameNumber);
    }
    //Ava: transactions won't solve it alone, two users can change CarStatus at the same time
    // this method: returns int, if above method return can be changed I can use that
    public int updateStatusIfLeaseable(String frameNumber, CarStatus newStatus){
        String sql = "UPDATE CAR SET status = ? " +
                "WHERE frame_number = ? AND status = 'LEASEABLE'";
        return jdbcTemplate.update(sql, newStatus.name(), frameNumber);
    }

    // Jesper - Skifter kun status, hvis bilen stadig har den forventede nuværende status.
    public int transitionCarStatusByFrameNumber(String frameNumber, CarStatus currentStatus, CarStatus newStatus) {
        String sql = "UPDATE Car SET status = ? WHERE frame_number = ? AND status = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newStatus.name());
            statement.setString(2, frameNumber);
            statement.setString(3, currentStatus.name());
            return statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not transition car status", exception);
        }
    }

    //Ava,
    public Car getCarByCarNumber(int carNumber) {
        String sql = """
                SELECT c.car_number, c.frame_number, c.trim_level_id,
                       c.steel_price, c.registration_fee, c.co2_emission, c.status,
                       tl.trim_level_name, cm.model_name, b.brand_name
                FROM car c
                JOIN trimlevel tl ON c.trim_level_id = tl.trim_level_id
                JOIN carmodel cm ON tl.model_id = cm.model_id
                JOIN brand b ON cm.brand_id = b.brand_id
                WHERE c.car_number = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, carNumber);
            return getCar(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("No car with this car number", exception);
        }

    }

    //Nicklas, Ava
    private Car mapCar(ResultSet resultSet) throws SQLException {
        return new Car(
                resultSet.getInt("car_number"),
                resultSet.getString("frame_number"),
                resultSet.getString("brand_name"),
                resultSet.getString("model_name"),
                resultSet.getString("trim_level_name"),
                resultSet.getInt("trim_level_id"),
                resultSet.getBigDecimal("steel_price"),
                resultSet.getBigDecimal("registration_fee"),
                resultSet.getDouble("co2_emission"),
                CarStatus.valueOf(resultSet.getString("status"))
        );
    }

    //Ava, extracted method
    @Nullable
    private Car getCar(PreparedStatement statement) throws SQLException {
        try (ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return null;
            }
            return mapCar(resultSet);
        }
    }

    public List<Car> getCarsByCarNumbers(List<Integer> carNumbers) {
        List<Car> cars = new ArrayList<>();

        if (carNumbers.isEmpty()) {
            return cars; // "IN ()" is invalid SQL, so stop early
        }

        // Build "?, ?, ?" - one ? for each car number
        String placeholders = "?";
        for (int i = 1; i < carNumbers.size(); i++) {
            placeholders = placeholders + ", ?";
        }

        String sql = "SELECT c.car_number, c.frame_number, c.trim_level_id, " +
                "c.steel_price, c.registration_fee, c.co2_emission, c.status, " +
                "tl.trim_level_name, cm.model_name, b.brand_name " +
                "FROM car c " +
                "JOIN trimlevel tl ON c.trim_level_id = tl.trim_level_id " +
                "JOIN carmodel cm ON tl.model_id = cm.model_id " +
                "JOIN brand b ON cm.brand_id = b.brand_id " +
                "WHERE c.car_number IN (" + placeholders + ")";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Fill the ? marks with the car numbers, one at a time
            int index = 1;
            for (int carNumber : carNumbers) {
                statement.setInt(index, carNumber);
                index++;
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    cars.add(mapCar(resultSet));
                }
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve cars", exception);
        }
        return cars;
    }
}
