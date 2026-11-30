package dk.kea.projekt3_gruppe_3.Repository;


import dk.kea.projekt3_gruppe_3.Model.*;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RentalAgreementRepository {
    private final DataSource dataSource;

    public RentalAgreementRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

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

            statement.setDate(1, java.sql.Date.valueOf(endDate));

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

    private RentalAgreement mapRowToRentalAgreement(ResultSet resultSet) throws SQLException {

        return new RentalAgreement(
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
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("name"),
                        Role.valueOf(resultSet.getString("role"))
                )


        );
    }
}
