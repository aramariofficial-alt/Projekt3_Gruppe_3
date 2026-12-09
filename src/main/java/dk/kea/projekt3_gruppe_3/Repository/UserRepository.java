package dk.kea.projekt3_gruppe_3.Repository;

import dk.kea.projekt3_gruppe_3.Model.Role;
import dk.kea.projekt3_gruppe_3.Model.User;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Ansvarlig Philip
@Repository
public class UserRepository {

    private final DataSource dataSource;

    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Ansvarlig: Owen
    // Valider en bruger og hent hele brugeren (bruges til created_by)
    public User findByUsernameAndPassword(String username, String password) {

        String sql = "SELECT user_id, username, password, name, role FROM user WHERE username = ? AND password = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("user_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password"),
                            resultSet.getString("name"),
                            Role.valueOf(resultSet.getString("role"))
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return null;

        }
    }