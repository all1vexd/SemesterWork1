package ru.itis.repository.user.impl;

import ru.itis.model.User;
import ru.itis.repository.user.UserRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;

public class UserRepositoryImpl implements UserRepository {

    private static final String USER_TABLE_CREATE_QUERY = """
            CREATE TABLE IF NOT EXISTS users (
                id BIGSERIAL PRIMARY KEY,
                full_name VARCHAR(255),
                email VARCHAR(255) UNIQUE NOT NULL,
                password_hash VARCHAR(512) NOT NULL,
                salt VARCHAR(50),
                registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

    private static final String SAVE_USER_QUERY = """
            INSERT INTO users (full_name, email, passwordHash, salt, registrationDate) VALUES (?, ?, ?, ?, ?) RETURNING id;
            """;

    private static final String GET_USER_BY_ID_QUERY = """
            SELECT * FROM users WHERE id = ?;
            """;

    private static final String GET_USER_BY_EMAIL_QUERY = """
            SELECT * FROM users WHERE email = ?;
            """;

    private static final String SET_USER_QUERY = """
            UPDATE users SET full_name = ?, email = ? WHERE id = ?;
            """;

    private static final String DELETE_USER_BY_ID_QUER = """
            DELETE FROM users WHERE id = ?;
            """;

    private final Properties properties;
    private final String url;

    public UserRepositoryImpl() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        properties = new Properties();
        InputStream is = getClass().getResourceAsStream("/application.properties");
        try {
            properties.load(is);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        url = properties.getProperty("url");
        try(Connection connection = DriverManager.getConnection(url, properties);
            Statement statement = connection.createStatement()) {
            statement.executeUpdate(USER_TABLE_CREATE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public Long save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(SAVE_USER_QUERY)) {
            preparedStatement.setString(1, user.getFullName());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setString(3, user.getPasswordHash());
            preparedStatement.setString(4, user.getSalt());
            preparedStatement.setObject(5, user.getRegistrationDate());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong("id");
                    return id;
                } else {
                    throw new SQLException("Could not save user");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User id cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(GET_USER_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toUser(resultSet));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("User email cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(GET_USER_BY_EMAIL_QUERY)) {
            preparedStatement.setString(1, email);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toUser(resultSet));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(SET_USER_QUERY)) {
            preparedStatement.setString(1, user.getFullName());
            preparedStatement.setString(2, user.getEmail());
            preparedStatement.setLong(3, user.getId());
            int changed = preparedStatement.executeUpdate();
            if (changed != 1) {
                throw new RuntimeException("User not found with id " + user.getId());
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User id cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(DELETE_USER_BY_ID_QUER)) {
            preparedStatement.setLong(1, id);
            int changed = preparedStatement.executeUpdate();
            if (changed != 1) {
                throw new RuntimeException("User not found with id " + id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private User toUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getLong("id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("passwordHash"),
                resultSet.getString("salt"),
                (LocalDateTime) resultSet.getObject("registrationDate")
        );
    }
}
