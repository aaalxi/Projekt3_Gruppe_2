package com.example.projekt3_gruppe_2.repository;

import com.example.projekt3_gruppe_2.model.ConditionReport;
import com.example.projekt3_gruppe_2.model.Damage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ConditionReportRepository {

    @Autowired
    DataSource dataSource;

    public ConditionReportRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Jesper - Henter rapporten og alle tilknyttede skader; LEFT JOIN medtager også rapporter uden skader.
    public ConditionReport getConditionReportById(int reportId) {
        String sql = """
                SELECT cr.report_id, cr.car_number, cr.kilometers_driven, cr.excess_kilometers,
                       d.damage_id, d.description, d.price
                FROM ConditionReport cr
                LEFT JOIN Damage d ON d.report_id = cr.report_id
                WHERE cr.report_id = ?
                ORDER BY d.damage_id
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                ConditionReport report = new ConditionReport(
                        resultSet.getInt("report_id"),
                        resultSet.getInt("car_number"),
                        resultSet.getInt("kilometers_driven"),
                        resultSet.getInt("excess_kilometers")
                );
                do {
                    if (resultSet.getObject("damage_id") != null) {
                        report.getDamages().add(new Damage(
                                resultSet.getInt("damage_id"),
                                resultSet.getString("description"),
                                resultSet.getBigDecimal("price")
                        ));
                    }
                } while (resultSet.next());
                return report;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve condition report", exception);
        }
    }

    // Jesper - Gemmer rapport og skader i samme transaktion; userId udfylder rapportens obligatoriske foreign key.
    public int saveConditionReport(ConditionReport report, int userId) {
        if (report == null) {
            throw new IllegalArgumentException("Condition report must not be null");
        }
        if (report.getDamages() == null) {
            throw new IllegalArgumentException("Condition report damages must not be null");
        }

        String insertReportSql = """
                INSERT INTO ConditionReport (kilometers_driven, excess_kilometers, car_number, user_id)
                VALUES (?, ?, ?, ?)
                """;
        String insertDamageSql = """
                INSERT INTO Damage (description, price, report_id)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int reportId;
                List<Integer> damageIds = new ArrayList<>();
                try (PreparedStatement statement = connection.prepareStatement(
                        insertReportSql, Statement.RETURN_GENERATED_KEYS)) {
                    statement.setInt(1, report.getKilometersDriven());
                    statement.setInt(2, report.getExcessKilometers());
                    statement.setInt(3, report.getCarNumber());
                    statement.setInt(4, userId);
                    statement.executeUpdate();
                    try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                        if (!generatedKeys.next()) {
                            throw new SQLException("Saving condition report failed; no ID was returned");
                        }
                        reportId = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        insertDamageSql, Statement.RETURN_GENERATED_KEYS)) {
                    // Jesper - Alle skader gemmes med den nye rapport som foreign key.
                    for (Damage damage : report.getDamages()) {
                        statement.setString(1, damage.getDescription());
                        statement.setBigDecimal(2, damage.getPrice());
                        statement.setInt(3, reportId);
                        statement.executeUpdate();

                        try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                            if (!generatedKeys.next()) {
                                throw new SQLException("Saving damage failed; no ID was returned");
                            }
                            damageIds.add(generatedKeys.getInt(1));
                        }
                    }
                }

                connection.commit();
                report.setReportId(reportId);
                for (int i = 0; i < damageIds.size(); i++) {
                    report.getDamages().get(i).setDamageId(damageIds.get(i));
                }
                return reportId;
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not save condition report", exception);
        }
    }
}
