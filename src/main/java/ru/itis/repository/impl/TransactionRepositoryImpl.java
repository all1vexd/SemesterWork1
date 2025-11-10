package ru.itis.repository.impl;

import ru.itis.enums.CategoryType;
import ru.itis.model.Category;
import ru.itis.model.Transaction;
import ru.itis.repository.TransactionRepository;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class TransactionRepositoryImpl implements TransactionRepository {

    private static final String TRANSACTION_TABLE_CREATE_QUERY = """
            CREATE TABLE IF NOT EXISTS transaction (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                account_id BIGINT NOT NULL REFERENCES account(id),
                category_id BIGINT NOT NULL REFERENCES category(id),
                amount DECIMAL(19,4) NOT NULL,
                transaction_date TIMESTAMP NOT NULL,
                description TEXT
            );
            """;

    private static final String ADD_TRANSACTION_QUERY = """
            INSERT INTO transaction (user_id, account_id, category_id, amount, transaction_date, description) VALUES (?, ?, ?, ?, ?, ?);
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT * FROM transaction WHERE id = ?;
            """;

    private static final String FIND_BY_USER_ID = """
            SELECT * FROM transaction WHERE user_id = ?;
            """;

    private static final String FIND_BY_ACCOUNT_ID = """
            SELECT * FROM transaction WHERE account_id = ?;
            """;

    private static final String FIND_BY_CATEGORY_ID = """
            SELECT * FROM transaction WHERE category_id = ?;
            """;

    private static final String DELETE_TRANSACTION_QUERY = """
            DELETE FROM transaction WHERE id = ?;
            """;

    private static final String UPDATE_TRANSACTION_QUERY = """
            UPDATE transaction SET account_id = ?, category_id = ?, amount = ?, transaction_date = ?, description = ? WHERE id = ?;
            """;

    private Properties properties;
    private String url;

    public TransactionRepositoryImpl() {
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
            statement.executeUpdate(TRANSACTION_TABLE_CREATE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long save(Transaction transaction) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(ADD_TRANSACTION_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setLong(1, transaction.getUserId());
            preparedStatement.setLong(2, transaction.getAccountId());
            preparedStatement.setLong(3, transaction.getCategoryId());
            preparedStatement.setBigDecimal(4, transaction.getAmount());
            preparedStatement.setObject(5, transaction.getTransactionDate());
            preparedStatement.setString(6, transaction.getDescription());
            preparedStatement.executeUpdate();
            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong(1);
                    transaction.setId(id);
                    return id;
                } else {
                    return null;
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Transaction> findById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toTransaction(resultSet));
                } else {
                    return Optional.empty();
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Transaction> findByUserId(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_USER_ID)) {
            preparedStatement.setLong(1, userId);
            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(toTransaction(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Transaction> findByAccountId(Long accountId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ACCOUNT_ID)) {
            preparedStatement.setLong(1, accountId);
            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(toTransaction(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Transaction> findByCategoryId(Long categoryId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_CATEGORY_ID)) {
            preparedStatement.setLong(1, categoryId);
            List<Transaction> transactions = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(toTransaction(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return transactions;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_TRANSACTION_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Transaction transaction) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_TRANSACTION_QUERY)) {
            preparedStatement.setLong(1, transaction.getAccountId());
            preparedStatement.setLong(2, transaction.getCategoryId());
            preparedStatement.setBigDecimal(3, transaction.getAmount());
            preparedStatement.setObject(4, transaction.getTransactionDate());
            preparedStatement.setString(5, transaction.getDescription());
            preparedStatement.setLong(6, transaction.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Transaction toTransaction(ResultSet resultSet) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(resultSet.getLong("id"));
        transaction.setUserId(resultSet.getLong("user_id"));
        transaction.setAccountId(resultSet.getLong("account_id"));
        transaction.setCategoryId(resultSet.getLong("category_id"));

        BigDecimal amount = resultSet.getBigDecimal("amount");
        transaction.setAmount(amount != null ? amount : BigDecimal.ZERO);

        transaction.setDescription(resultSet.getString("description"));

        java.sql.Timestamp timestamp = resultSet.getTimestamp("transaction_date");
        if (timestamp != null) {
            transaction.setTransactionDate(timestamp.toLocalDateTime());
        }

        return transaction;
    }
}
