package ru.itis.repository.impl;

import ru.itis.enums.CategoryType;
import ru.itis.model.Category;
import ru.itis.model.User;
import ru.itis.repository.CategoryRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class CategoryRepositoryImpl implements CategoryRepository {

    private static final String CATEGORY_TABLE_CREATE_QUERY = """
            CREATE TABLE IF NOT EXISTS category (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                name VARCHAR(255) NOT NULL,
                type VARCHAR(10) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE'))
            );
            """;

    private static final String ADD_CATEGORY_QUERY = """
            INSERT INTO category (user_id, name, type) VALUES (?, ?, ?);
            """;

    private static final String FIND_BY_ID_QUERY = """
            SELECT * FROM category WHERE id = ?;
            """;

    private static final String FIND_BY_USER_ID_QUERY = """
            SELECT * FROM category WHERE user_id = ?;
            """;

    private static final String UPDATE_CATEGORY_QUERY = """
            UPDATE category SET name = ?, type = ? WHERE id = ?
            """;

    private static final String DELETE_CATEGORY_QUERY = """
            DELETE FROM category WHERE id = ?;
            """;

    private Properties properties;
    private String url;

    public CategoryRepositoryImpl() {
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
            statement.executeUpdate(CATEGORY_TABLE_CREATE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long save(Category category) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(ADD_CATEGORY_QUERY, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setLong(1, category.getUserId());
            preparedStatement.setString(2, category.getName());
            preparedStatement.setString(3, category.getType().name());
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong(1);
                    category.setId(id);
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
    public Optional<Category> findById(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toCategory(resultSet));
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
    public List<Category> findByUserId(Long userId) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(FIND_BY_USER_ID_QUERY)) {
            preparedStatement.setLong(1, userId);
            List<Category> categories = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(toCategory(resultSet));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            return categories;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Category category) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_CATEGORY_QUERY)) {
            preparedStatement.setString(1, category.getName());
            preparedStatement.setString(2, category.getType().name());
            preparedStatement.setLong(3, category.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id) {
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_CATEGORY_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Category toCategory(ResultSet resultSet) throws SQLException {
        return new Category(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getString("name"),
                CategoryType.valueOf(resultSet.getString("type"))
        );
    }
}
