package dk.kea.projekt3_gruppe_3.Repository;

import dk.kea.projekt3_gruppe_3.Model.*;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RentalAgreementRepository {
    private final DataSource dataSource;

    public RentalAgreementRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Ansvarlig: Owen
    public List<RentalAgreement> findActive() {
        String sql = """
                SELECT * FROM rental_agreement
                JOIN car ON rental_agreement.vehicle_number = car.vehicle_number
                JOIN customer ON rental_agreement.customer_id = customer.customer_id
                JOIN `user` ON rental_agreement.created_by = `user`.user_id
                WHERE CURDATE() BETWEEN rental_agreement.start_date AND rental_agreement.end_date""";

        List<RentalAgreement> activeRentalAgreements = new ArrayList<>();
        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                activeRentalAgreements.add(mapRowToRentalAgreement(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding active rental agreements", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return activeRentalAgreements;
    }

    // Marcus
    // Ansvarlig Philip
    public List<RentalAgreement> findEnded() {
        String sql = """
            SELECT * FROM rental_agreement
            JOIN car ON rental_agreement.vehicle_number = car.vehicle_number
            JOIN customer ON rental_agreement.customer_id = customer.customer_id
            JOIN `user` ON rental_agreement.created_by = `user`.user_id
            WHERE rental_agreement.end_date < CURDATE()
            """;

        List<RentalAgreement> endedRentalAgreements = new ArrayList<>();

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                endedRentalAgreements.add(mapRowToRentalAgreement(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding ended rental agreements", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return endedRentalAgreements;
    }

    // Marcus
    public void markAsReturned(int agreementId) {
        String sql = "UPDATE rental_agreement SET is_returned = TRUE WHERE agreement_id = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agreementId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Fejl ved markering af tilbagelevering", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Marcus
    public void unmarkAsReturned(int agreementId) {
        String sql = "UPDATE rental_agreement SET is_returned = FALSE WHERE agreement_id = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agreementId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Fejl ved fjernelse af tilbagelevering", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Marcus
    // Finder kommende aftaler, som endnu ikke er startet
    public List<RentalAgreement> findUpcoming() {
        String sql = """
            SELECT * FROM rental_agreement
            JOIN car ON rental_agreement.vehicle_number = car.vehicle_number
            JOIN customer ON rental_agreement.customer_id = customer.customer_id
            JOIN `user` ON rental_agreement.created_by = `user`.user_id
            WHERE rental_agreement.start_date > CURDATE()
            """;

        List<RentalAgreement> upcomingRentalAgreements = new ArrayList<>();

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                upcomingRentalAgreements.add(mapRowToRentalAgreement(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding upcoming rental agreements", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return upcomingRentalAgreements;
    }

    // Ansvarlig: Owen
    // Henter de lejeaftaler, der slutter på en bestemt dato (forventede tilbageleveringer)
    public List<RentalAgreement> findByEndDate(LocalDate endDate) {
        String sql = """
                SELECT * FROM rental_agreement
                JOIN car ON rental_agreement.vehicle_number = car.vehicle_number
                JOIN customer ON rental_agreement.customer_id = customer.customer_id
                JOIN `user` ON rental_agreement.created_by = `user`.user_id
                WHERE rental_agreement.end_date = ?""";

        List<RentalAgreement> rentalAgreements = new ArrayList<>();
        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDate(1, Date.valueOf(endDate));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rentalAgreements.add(mapRowToRentalAgreement(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding rental agreements by end date", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return rentalAgreements;
    }

    // Marcus
    // Ansvarlig Philip
    public RentalAgreement findById(int agreementId) {
        String sql = """
            SELECT * FROM rental_agreement
            JOIN car ON rental_agreement.vehicle_number = car.vehicle_number
            JOIN customer ON rental_agreement.customer_id = customer.customer_id
            JOIN `user` ON rental_agreement.created_by = `user`.user_id
            WHERE rental_agreement.agreement_id = ?
            """;

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agreementId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToRentalAgreement(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding rental agreement by id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return null;
    }

    // Marcus
    // sletter en agreement ud fra id
    public void deleteAgreement(int agreementId) {
        String sql = "DELETE FROM rental_agreement WHERE agreement_id = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agreementId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting agreement");
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Marcus
    // Opdaterer en eksisterende lejeaftale i MySQL. Den bruger aftalens agreement_id til at finde rækken
    // og gemmer nyt afhentningssted, startdato, slutdato, månedspris og abonnementstype
    public void updateActiveAgreement(RentalAgreement rentalAgreement) {
        String sql = """
                UPDATE rental_agreement SET pickup_location = ?, start_date = ?, end_date = ?,
                monthly_price = ?, subscription_type = ? WHERE agreement_id = ?""";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, rentalAgreement.getPickupLocation());
            statement.setDate(2, java.sql.Date.valueOf(rentalAgreement.getStartDate()));
            statement.setDate(3, java.sql.Date.valueOf(rentalAgreement.getEndDate()));
            statement.setDouble(4, rentalAgreement.getMonthlyPrice());
            statement.setString(5, rentalAgreement.getSubscriptionType().name());
            statement.setInt(6, rentalAgreement.getAgreementId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating agreement");
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Ansvarlig: Johan
    public void saveRental(RentalAgreement agreement) {
        String sql = """
                    INSERT INTO rental_agreement ( vehicle_number, customer_id, created_by, pickup_location,
                    start_date, end_date, monthly_price, subscription_type)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, agreement.getCar().getVehicleNumber());
            statement.setInt(2, agreement.getCustomer().getCustomerId());
            statement.setInt(3, agreement.getCreatedBy().getUserId());
            statement.setString(4, agreement.getPickupLocation());
            statement.setDate(5, java.sql.Date.valueOf(agreement.getStartDate()));
            statement.setDate(6, java.sql.Date.valueOf(agreement.getEndDate()));
            statement.setDouble(7, agreement.getMonthlyPrice());
            statement.setString(8, agreement.getSubscriptionType().name());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Kunne ikke gemme aftalen", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Ansvarlig: Nico
    public List<RentalAgreement> findByVehicleNumber(int vehicleNumber) {
        String sql = """
            SELECT *
            FROM rental_agreement
            JOIN car ON rental_agreement.vehicle_number = car.vehicle_number
            JOIN customer ON rental_agreement.customer_id = customer.customer_id
            JOIN `user` ON rental_agreement.created_by = `user`.user_id
            WHERE rental_agreement.vehicle_number = ?
            ORDER BY rental_agreement.end_date DESC, rental_agreement.agreement_id DESC
            """;

        List<RentalAgreement> agreements = new ArrayList<>();
        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    agreements.add(mapRowToRentalAgreement(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kunne ikke hente bilens lejeaftaler", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return agreements;
    }

    // Ansvarlig: Owen
    private RentalAgreement mapRowToRentalAgreement(ResultSet resultSet) throws SQLException {
        RentalAgreement agreement = new RentalAgreement(
                resultSet.getInt("agreement_id"),
                new Car(
                        resultSet.getInt("vehicle_number"),
                        resultSet.getString("chassis_number"),
                        resultSet.getString("brand"),
                        resultSet.getString("model"),
                        resultSet.getString("color"),
                        CarStatus.valueOf(resultSet.getString("status"))
                ),
                new Customer(resultSet.getInt("customer_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email"),
                        resultSet.getString("phone"),
                        resultSet.getString("address")
                ),
                resultSet.getString("pickup_location"),
                resultSet.getDate("start_date").toLocalDate(),
                resultSet.getDate("end_date").toLocalDate(),
                resultSet.getDouble("monthly_price"),
                SubscriptionType.valueOf(resultSet.getString("subscription_type")),
                new User(
                        resultSet.getInt("created_by"),
                        resultSet.getString("password"),
                        resultSet.getString("name"),
                        Role.valueOf(resultSet.getString("role"))
                )
        );
        agreement.setReturned(resultSet.getBoolean("is_returned"));
        return agreement;
    }
}
