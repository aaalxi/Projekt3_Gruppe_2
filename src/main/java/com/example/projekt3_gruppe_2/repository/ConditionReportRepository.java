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

    private static final String CONDITION_REPORT_SELECT = """
            SELECT cr.report_id, cr.car_number, cr.kilometers_driven, cr.excess_kilometers,
                   d.damage_id, d.description, d.price
            FROM ConditionReport cr
            LEFT JOIN Damage d ON d.report_id = cr.report_id
            WHERE cr.report_id = ?
            ORDER BY d.damage_id
            """;

    @Autowired
    DataSource dataSource;

    public ConditionReportRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Jesper - Henter rapporten og alle tilknyttede skader; LEFT JOIN medtager også rapporter uden skader.
    public ConditionReport getConditionReportById(int reportId) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(CONDITION_REPORT_SELECT)) {
            statement.setInt(1, reportId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapConditionReport(resultSet) : null;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve condition report", exception);
        }
    }

    public ConditionReport getConditionReportByCarNumber(int carNumber) {
        String sql = """
                SELECT cr.report_id, cr.car_number, cr.kilometers_driven, cr.excess_kilometers,
                       d.damage_id, d.description, d.price
                FROM ConditionReport cr
                LEFT JOIN Damage d ON d.report_id = cr.report_id
                WHERE cr.car_number = ?
                ORDER BY d.damage_id
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, carNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapConditionReport(resultSet) : null;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not retrieve condition report for car", exception);
        }
    }

    // Jesper - Samler resultatets rapport- og skaderækker til ét ConditionReport-objekt.
    private ConditionReport mapConditionReport(ResultSet resultSet) throws SQLException {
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

    // Jesper - Gemmer rapport og skader i samme transaktion; userId udfylder rapportens obligatoriske foreign key.
    public int saveConditionReport(ConditionReport report, int userId) {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int reportId = insertReport(connection, report, userId);
                List<Integer> damageIds = insertDamages(connection, report.getDamages(), reportId);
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

    private int insertReport(Connection connection, ConditionReport report, int userId) throws SQLException {
        String sql = """
                INSERT INTO ConditionReport (kilometers_driven, excess_kilometers, car_number, user_id)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, report.getKilometersDriven());
            statement.setInt(2, report.getExcessKilometers());
            statement.setInt(3, report.getCarNumber());
            statement.setInt(4, userId);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Saving condition report failed; no ID was returned");
                }
                return generatedKeys.getInt(1);
            }
        }
    }

    // Jesper - Gemmer skaderne med rapportens id og returnerer deres genererede id'er.
    private List<Integer> insertDamages(Connection connection, List<Damage> damages, int reportId)
            throws SQLException {
        String sql = """
                INSERT INTO Damage (description, price, report_id)
                VALUES (?, ?, ?)
                """;
        List<Integer> damageIds = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (Damage damage : damages) {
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
        return damageIds;
    }

    // Nicklas - Gets all condition reports, newest first, each with its damages
    public List<ConditionReport> getAllConditionReports() {
        String sql = "SELECT report_id, car_number, kilometers_driven " +
                "FROM ConditionReport ORDER BY report_id DESC";
        String damageSql = "SELECT description, price FROM Damage WHERE report_id = ?";

        List<ConditionReport> reports = new ArrayList<>();

        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false); // start transaction
            try {

                // Step 1: all reports
                try (PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ConditionReport report = new ConditionReport();
                        report.setReportId(rs.getInt("report_id"));
                        report.setCarNumber(rs.getInt("car_number"));
                        report.setKilometersDriven(rs.getInt("kilometers_driven"));
                        reports.add(report);
                    }
                }

                // Step 2: the damages of each report (same connection, same prepared statement)
                try (PreparedStatement ps = con.prepareStatement(damageSql)) {
                    for (ConditionReport report : reports) {
                        ps.setInt(1, report.getReportId());

                        List<Damage> damages = new ArrayList<>();
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                Damage damage = new Damage();
                                damage.setDescription(rs.getString("description"));
                                damage.setPrice(rs.getBigDecimal("price"));
                                damages.add(damage);
                            }
                        }
                        report.setDamages(damages);
                    }
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not load condition reports", e);
        }
        return reports;
    }
}