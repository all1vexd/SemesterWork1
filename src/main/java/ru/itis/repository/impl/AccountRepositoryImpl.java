package ru.itis.repository.impl;

import ru.itis.model.Account;
import ru.itis.model.User;
import ru.itis.repository.AccountRepository;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class AccountRepositoryImpl implements AccountRepository {

    private static final String ACCOUNT_TABLE_CREATE_QUERY = """
            CREATE TABLE account (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                name VARCHAR(255) NOT NULL,
                currency VARCHAR(10) NOT NULL,
                initial_balance DECIMAL(19, 4) NOT NULL,
            """;

    private static final String ADD_ACCOUNT_QUERY = """
            INSERT INTO account (user_id, name, currency, initial_balance) VALUES(?, ?, ?, ?);
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT * FROM account WHERE id = ?;
            """;

    private static final String UPDATE_BALANCE_QUERY = """
            UPDATE account SET initial_balance = ? WHERE id = ?;
            """;

    private static final String DELETE_ACCOUNT_QUERY = """
            DELETE FROM account WHERE id = ?;
            """;

    private static final String FIND_ACCESS_ACCOUNTS_QUERY = """
            SELECT a.* 
            FROM account a
            WHERE a.user_id = ?  -- 1. Счета, где пользователь - владелец
            
            UNION
            
            SELECT a.* 
            FROM account a
            JOIN user_account_link ual 
            ON a.id = ual.account_id
            WHERE ual.user_id = ?; -- 2. Счета, где пользователь - участник
            """;

    private static final String ADD_PARTICIPANT_QUERY = """
            INSERT INTO user_account_link (account_id, user_id) VALUES (?, ?);
            """;

    private static final String REMOVE_PARTICIPANT_QUERY = """
            DELETE FROM user_account_link WHERE account_id = ? AND user_id = ?;
            """;

    private Properties properties;
    private String url;

    public AccountRepositoryImpl() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        properties = new Properties();
        InputStream inputStream = getClass().getResourceAsStream("/application.properties");
        try {
            properties.load(inputStream);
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
    public Long save(Account account) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(ADD_ACCOUNT_QUERY)) {
            preparedStatement.setLong(1, account.getUserId());
            preparedStatement.setString(2, account.getName());
            preparedStatement.setString(3, account.getCurrency());
            preparedStatement.setBigDecimal(4, account.getInitialBalance());
            preparedStatement.executeUpdate();
            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong("id");
                    account.setId(id);
                    return id;
                } else {
                    throw new SQLException("Creating account failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Account> findById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toAccount(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Account> findAccountsUserHasAccessTo(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_ACCESS_ACCOUNTS_QUERY)) {
            preparedStatement.setLong(1, userId);
            preparedStatement.setLong(2, userId);
            List<Account> accounts = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    accounts.add(toAccount(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return accounts;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void addParticipant(Long accountId, Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(ADD_PARTICIPANT_QUERY)) {
            preparedStatement.setLong(1, accountId);
            preparedStatement.setLong(2, userId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void removeParticipant(Long accountId, Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(REMOVE_PARTICIPANT_QUERY)) {
            preparedStatement.setLong(1, accountId);
            preparedStatement.setLong(2, userId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateInitialBalance(Long accountId, BigDecimal initialBalance) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_BALANCE_QUERY)) {
            preparedStatement.setBigDecimal(1, initialBalance);
            preparedStatement.setLong(2, accountId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_ACCOUNT_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.executeUpdate();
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
