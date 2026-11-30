package dk.kea.projekt3_gruppe_3.Repository;

import dk.kea.projekt3_gruppe_3.Model.User;
import dk.kea.projekt3_gruppe_3.Model.Role;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository

public class UserRepository {

    private final DataSource dataSource;

    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // Henter alle User
    public List<User> findAllUsers() {
        String sql = "SELECT * FROM user";
        List<User> users = new ArrayList<>();

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                users.add(mapRowToUser(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding all users", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return users;
    }

    // Henter en bestemt user ud fra userId
    public User findUserById(int userId) {
        String sql = "SELECT * FROM user WHERE userId = ?";
        User user = null;

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    user = mapRowToUser(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding user by id", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

        return user;
    }

    // Opretter en ny user i databasen
    public void saveUser(User user) {
        String sql = "INSERT INTO user (userId, username, password, name, role) VALUES (?, ?, ?, ?, ?)";

         //Finder det største userId og ligger 1 til - til brug for automatisk oprettelse af brugerId
         //String sql2 = "SELECT max(user_id)+1 AS maxuserid FROM projekt3_gruppe_3_db.user;";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, user.getUserId());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getName());
            statement.setString(5, user.getRole().name());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error saving user", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }
    }

    // Sletter en bestemt user ud fra username
    public void deleteUser(String username) {
        String sql = "delete from user where username = ?";

        Connection connection = DataSourceUtils.getConnection(dataSource);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting user by username", e);
        } finally {
            DataSourceUtils.releaseConnection(connection, dataSource);
        }

    }


    // Hjælpemetode til at oprette et User-objekt fra databasen
    private User mapRowToUser(ResultSet resultSet) throws SQLException {

        return new User(
                resultSet.getInt("userId"),
                resultSet.getString("username"),
                resultSet.getString("password"),
                resultSet.getString("name"),
                Role.valueOf(resultSet.getString("role"))
        );
    }

}
