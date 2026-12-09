package dk.kea.projekt3_gruppe_3.Repository;

import dk.kea.projekt3_gruppe_3.Model.Damage;
import dk.kea.projekt3_gruppe_3.Model.DamageReport;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Repository
public class DamageReportRepository {

    private final DataSource dataSource;

    // Modtager datakilden.
    public DamageReportRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Gemmer rapporten og returnerer dens nye ID.
    // Ansvarlig: Johan
    public int saveReport(DamageReport damageReport) {
        String sql = "INSERT INTO damage_report (agreement_id, created_by, report_date) VALUES (?, ?, ?)";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, damageReport.getRentalAgreement().getAgreementId());
            statement.setInt(2, damageReport.getCreatedBy().getUserId());
            statement.setObject(3, damageReport.getReportDate());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {  //getGeneratedKeys() er en Java-metode, der henter det ID, som databasen lige har givet den nye skadesrapport.
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new RuntimeException("Intet id genereret");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving damage report");
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Gemmer en skade på den angivne rapport.
    public void saveDamage(int reportId, Damage damage) {
        String sql = "INSERT INTO damage (report_id, description, price) VALUES (?, ?, ?)";
        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);
            statement.setString(2, damage.getDescription());
            statement.setDouble(3, damage.getPrice());

            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error Saving damage");
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Henter rapporten og dens skader ud fra lejeaftalens ID.
    // Ansvarlig: Johan
    public DamageReport findByAgreementId(int agreementId) {
        String sql = "SELECT report_id, report_date FROM damage_report WHERE agreement_id = ?";
        Connection connection = DataSourceUtils.getConnection(dataSource);

        try {
            DamageReport report;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, agreementId);

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (!resultSet.next()) {
                        return null;
                    }

                    report = new DamageReport(
                            resultSet.getInt("report_id"),
                            null,
                            resultSet.getDate("report_date").toLocalDate(),
                            null
                    );
                }
            }

            loadDamages(connection, report);
            return report;
        } catch (SQLException e) {
            throw new RuntimeException("Kunne ikke hente skadesrapporten", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Finder lejeaftalens ID ud fra rapportens ID.
    // Ansvarlig: Johan
    // Ansvarlig: Nico
    public int findAgreementIdByReportId(int reportId) {
        String sql = "SELECT agreement_id FROM damage_report WHERE report_id = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("agreement_id");
                }
                throw new RuntimeException("Skadesrapport blev ikke fundet");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Fejl ved søgning efter lejeaftale", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Henter rapportens skader og føjer dem til rapporten.
    // Ansvarlig: Johan
    private void loadDamages(Connection connection, DamageReport report) throws SQLException {
        String sql = """
            SELECT damage_id, description, price
            FROM damage
            WHERE report_id = ?
            ORDER BY damage_id
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, report.getReportId());

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Damage damage = new Damage(
                            resultSet.getInt("damage_id"),
                            resultSet.getString("description"),
                            resultSet.getDouble("price")
                    );

                    report.addDamage(damage);
                }
            }
        }
    }
}
