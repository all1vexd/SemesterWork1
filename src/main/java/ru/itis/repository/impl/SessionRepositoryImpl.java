package ru.itis.repository.impl;

import ru.itis.model.Session;
import ru.itis.repository.SessionRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;

public class SessionRepositoryImpl implements SessionRepository {

    private static final String SESSION_TABLE_CREATE_QUERY = """
            CREATE TABLE IF NOT EXISTS sessions (
                session_id VARCHAR(50) PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                expire_at TIMESTAMP NOT NULL
            );
            """;

    private static final String ADD_SESSION_QUERY = """
            INSERT INTO sessions (session_id, user_id, expire_at) VALUES (?, ?, ?);
            """;

    private static final String GET_SESSION_BY_SESSION_ID_QUERY = """
            SELECT * FROM sessions WHERE session_id = ?;
            """;

    private static final String DELETE_SESSION_QUERY = """
            DELETE FROM sessions WHERE session_id = ?;
            """;

    private static final String DELETE_ALL_SESSIONS_BY_USER_ID_QUERY = """
            DELETE FROM sessions WHERE user_id = ?;
            """;

    private Properties properties;
    private String url;

    public SessionRepositoryImpl() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        properties = new Properties();
        InputStream in = getClass().getResourceAsStream("/application.properties");
        try {
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        url = properties.getProperty("url");
        try (Connection connection = DriverManager.getConnection(url, properties);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(SESSION_TABLE_CREATE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addSession(Long userId, String sessionId, LocalDateTime expireAt) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(ADD_SESSION_QUERY)) {
            preparedStatement.setString(1, sessionId);
            preparedStatement.setLong(2, userId);
            preparedStatement.setTimestamp(3, Timestamp.valueOf(expireAt));
            preparedStatement.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Session> getSessionById(String sessionId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(GET_SESSION_BY_SESSION_ID_QUERY)) {
            preparedStatement.setString(1, sessionId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toSession(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(String sessionId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_SESSION_QUERY)) {
            preparedStatement.setString(1, sessionId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteAllSessions(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_ALL_SESSIONS_BY_USER_ID_QUERY)) {
            preparedStatement.setLong(1, userId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Session toSession(ResultSet resultSet) throws SQLException {
        return new Session(
                resultSet.getString("session_id"),
                resultSet.getLong("user_id"),
                resultSet.getTimestamp("expire_at").toLocalDateTime()
        );
    }
}
