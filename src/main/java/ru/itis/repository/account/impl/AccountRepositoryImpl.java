package ru.itis.repository.account.impl;

import ru.itis.model.Account;
import ru.itis.model.User;
import ru.itis.repository.account.AccountRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class AccountRepositoryImpl implements AccountRepository {

    private static final String ACCOUNT_TABLE_CREATE_QUERY = """
            CREATE TABLE IF NOT EXISTS accounts (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT REFERENCES users(id) NOT NULL,
                name VARCHAR(255) NOT NULL,
                currency VARCHAR(3) NOT NULL,
                initial_balance DECIMAL(10,2) NOT NULL,
                UNIQUE (user_id, name)
            );        
            """;

    private static final String SAVE_ACCOUNT_QUERY = """
            INSERT INTO account (user_id, name, currency, initial_balance) VALUES (?, ?, ?, ?) RETURNING id;
            """;

    private static final String GET_ACCOUNT_BY_ID_QUERY = """
            SELECT * FROM account WHERE id = ? AND user_id = ?;
            """;

    private static final String GET_ALL_ACCOUNTS_BY_USER_ID_QUERY = """
            SELECT * FROM account WHERE user_id = ?;
            """;

    private static final String UPDATE_USER_QUERY = """
            UPDATE account SET name = ?, currency = ?, initial_balance = ? WHERE id = ? AND user_id = ?;
            """;

    private static final String DELETE_ACCOUNT_QUERY = """
            DELETE FROM account WHERE id = ? AND user_id = ?;
            """;

    private final Properties properties;
    private final String url;

    public AccountRepositoryImpl() {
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
        try (Connection connection = DriverManager.getConnection(url, properties);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(ACCOUNT_TABLE_CREATE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long save(Account account, Long userId) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        } else if (userId == null) {
            throw new IllegalArgumentException("userId is null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(SAVE_ACCOUNT_QUERY)) {
            preparedStatement.setLong(1, userId);
            preparedStatement.setString(2, account.getName());
            preparedStatement.setString(3, account.getCurrency());
            preparedStatement.setBigDecimal(4, account.getInitialBalance());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong("id");
                } else {
                    throw new SQLException("Failed to save account");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Account> findById(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("Id and UserId cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(GET_ACCOUNT_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.setLong(2, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toAccount(resultSet));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Account> findAllByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_ACCOUNTS_BY_USER_ID_QUERY)) {
            preparedStatement.setLong(1, userId);
            List<Account> accounts = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    accounts.add(toAccount(resultSet));
                }
            }
            return accounts;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Account account, Long userId) {
        if (account == null) {
            throw new IllegalArgumentException("account is null");
        } else if (userId == null) {
            throw new IllegalArgumentException("userId is null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_USER_QUERY)) {
            preparedStatement.setString(1, account.getName());
            preparedStatement.setString(2, account.getCurrency());
            preparedStatement.setBigDecimal(3, account.getInitialBalance());
            preparedStatement.setLong(4, account.getId());
            preparedStatement.setLong(5, userId);
            int changed = preparedStatement.executeUpdate();
            if (changed != 1) {
                throw new SQLException("Failed to update account");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("id and userId cannot be null");
        }
        try(Connection connection = DriverManager.getConnection(url, properties);
            PreparedStatement preparedStatement = connection.prepareStatement(DELETE_ACCOUNT_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.setLong(2, userId);
            int changed = preparedStatement.executeUpdate();
            if (changed != 1) {
                throw new SQLException("Failed to delete account");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Account toAccount(ResultSet resultSet) throws SQLException {
        return new Account(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getString("name"),
                resultSet.getString("currency"),
                resultSet.getBigDecimal("initial_balance"),
                null
        );
    }
}
