package ru.itis.repository.impl;

import ru.itis.model.Budget;
import ru.itis.model.Transaction;
import ru.itis.repository.BudgetRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class BudgetRepositoryImpl implements BudgetRepository {

    private static final String BUDGET_TABLE_CREATE_QUERY = """
            CREATE TABLE IF NOT EXISTS budget (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                category_id BIGINT NOT NULL REFERENCES category(id),
                limit_amount DECIMAL(19,4) NOT NULL,
                start_date TIMESTAMP NOT NULL,
                end_date TIMESTAMP NOT NULL
            );
            """;

    private static final String ADD_BUDGET_QUERY = """
            INSERT INTO budget (user_id, category_id, limit_amount, start_date, end_date) VALUES (?, ?, ?, ?, ?);
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT * FROM budget WHERE id = ?;
            """;

    private static final String FIND_BY_USER_ID_QUERY = """
            SELECT * FROM budget WHERE user_id = ?;
            """;

    private static final String FIND_BY_CATEGORY_ID_QUERY = """
            SELECT * FROM budget WHERE category_id = ?;
            """;

    private static final String DELETE_BUDGET_QUERY = """
            DELETE FROM budget WHERE id = ?;
            """;

    private static final String UPDATE_BUDGET_QUERY = """
            UPDATE budget SET category_id = ?, limit_amount = ?, start_date = ?, end_date = ? WHERE id = ?;
            """;

    private Properties properties;
    private String url;

    public BudgetRepositoryImpl() {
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
            statement.executeUpdate(BUDGET_TABLE_CREATE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long save(Budget budget) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(ADD_BUDGET_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setLong(1, budget.getUserId());
            preparedStatement.setLong(2, budget.getCategoryId());
            preparedStatement.setBigDecimal(3, budget.getLimitAmount());
            preparedStatement.setObject(4, budget.getStartDate());
            preparedStatement.setObject(5, budget.getEndDate());
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong(1);
                    budget.setId(id);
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
    public Optional<Budget> findById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toBudget(resultSet));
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
    public List<Budget> findByUserId(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_USER_ID_QUERY)) {
            preparedStatement.setLong(1, userId);
            List<Budget> budgets = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    budgets.add(toBudget(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return budgets;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Budget> findByCategoryId(Long categoryId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_CATEGORY_ID_QUERY)) {
            preparedStatement.setLong(1, categoryId);
            List<Budget> budgets = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    budgets.add(toBudget(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return budgets;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_BUDGET_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Budget budget) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_BUDGET_QUERY)) {
            preparedStatement.setLong(1, budget.getCategoryId());
            preparedStatement.setBigDecimal(2, budget.getLimitAmount());
            preparedStatement.setObject(3, budget.getStartDate());
            preparedStatement.setObject(4, budget.getEndDate());
            preparedStatement.setLong(5, budget.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Budget toBudget(ResultSet resultSet) throws SQLException {
        return new Budget(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getLong("category_id"),
                resultSet.getBigDecimal("limit_amount"),
                (LocalDateTime) resultSet.getObject("start_date"),
                (LocalDateTime) resultSet.getObject("end_date")
        );
    }
}
