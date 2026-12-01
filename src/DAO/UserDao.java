package DAO;

import contracts.UserRepository;
import exceptions.PersistenceException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import model.User;

public class UserDao implements UserRepository {
    private final ConnectionProvider connectionProvider;

    public UserDao() {
        this(DatabaseHelper::getConnection);
    }

    public UserDao(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Optional<User> findByCredentials(String username, String password, String division) {
        String sql = "SELECT id, username, division FROM users WHERE username = ? AND password = ? AND division = ?";
        try (Connection connection = connectionProvider.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, division);
            statement.setMaxRows(2);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                User user = new User(result.getInt("id"), result.getString("username"),
                        result.getString("division"));
                if (result.next()) {
                    return Optional.empty();
                }
                return Optional.of(user);
            }
        } catch (SQLException | IllegalStateException e) {
            throw new PersistenceException("Could not check login credentials.", e);
        }
    }
}
