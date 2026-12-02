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

@Repository
public class UserRepository {

    private final DataSource dataSource;

    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Valider en bruger
    public Role getUserRole(String username, String password) {

        String sql = "SELECT role FROM user WHERE username = ? AND password = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Role.valueOf(resultSet.getString("role"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding role for user", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return null;

        }
    }