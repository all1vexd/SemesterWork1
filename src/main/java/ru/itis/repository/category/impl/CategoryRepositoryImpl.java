package ru.itis.repository.category.impl;

import ru.itis.enums.CategoryType;
import ru.itis.model.Category;
import ru.itis.repository.category.CategoryRepository;

import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class CategoryRepositoryImpl implements CategoryRepository {

    private static final String CREATE_TABLE_QUERY = """
            CREATE TABLE IF NOT EXISTS categories (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT REFERENCES users(id),
                name VARCHAR(255) NOT NULL,
                type VARCHAR(10) NOT NULL
            );
            """;

    private static final String SAVE_CATEGORY_QUERY = """
            INSERT INTO categories (user_id, name, type) VALUES (?, ?, ?) RETURNING id;
            """;

    private static final String GET_BY_ID_QUERY = """
            SELECT * FROM categories WHERE id = ? AND user_id = ?;
            """;

    private static final String GET_BY_NAME_QUERY = """
            SELECT * FROM categories WHERE name = ? AND user_id = ?;
            """;

    private static final String GET_ALL_QUERY = """
            SELECT * FROM categories WHERE user_id IS NULL OR user_id = ?;
            """;

    private static final String UPDATE_CATEGORY_QUERY = """
            UPDATE categories SET name = ?, type = ? WHERE id = ? AND user_id = ?;
            """;

    private static final String DELETE_CATEGORY_QUERY = """
            DELETE FROM categories WHERE id = ? AND user_id = ?;
            """;

    private final String url;
    private final Properties properties;

    public CategoryRepositoryImpl() {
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
            statement.executeUpdate(CREATE_TABLE_QUERY);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Long save(Category category, Long userId) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        } else if (userId == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(SAVE_CATEGORY_QUERY)) {
            preparedStatement.setLong(1, userId);
            preparedStatement.setString(2, category.getName());
            preparedStatement.setString(3, category.getType().toString());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                } else {
                    throw new SQLException("Category already exists");
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Category> findById(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("Id and UserId cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(GET_BY_ID_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.setLong(2, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toCategory(resultSet));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Category> findByName(String name, Long userId) {
        if (name == null) {
            throw new IllegalArgumentException("Name cannot be null");
        } else if (userId == null) {
            throw new IllegalArgumentException("User id cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(GET_BY_NAME_QUERY)) {
            preparedStatement.setString(1, name);
            preparedStatement.setLong(2, userId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(toCategory(resultSet));
                } else {
                    return Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Category> findAllAvailable(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("userId cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_QUERY)) {
            preparedStatement.setLong(1, userId);
            List<Category> categories = new ArrayList<>();
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(toCategory(resultSet));
                }
            }
            return categories;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Category category, Long userId) {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        } else if (userId == null) {
            throw new IllegalArgumentException("UserId cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(UPDATE_CATEGORY_QUERY)) {
            preparedStatement.setString(1, category.getName());
            preparedStatement.setString(2, category.getType().toString());
            preparedStatement.setLong(3, category.getId());
            preparedStatement.setLong(4, userId);
            int changed = preparedStatement.executeUpdate();
            if (changed != 1) {
                throw new SQLException("Category not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("ID and User ID cannot be null");
        }
        try (Connection connection = DriverManager.getConnection(url, properties);
             PreparedStatement preparedStatement = connection.prepareStatement(DELETE_CATEGORY_QUERY)) {
            preparedStatement.setLong(1, id);
            preparedStatement.setLong(2, userId);
            int changed = preparedStatement.executeUpdate();
            if (changed != 1) {
                throw new SQLException("Category not found for ID " + id + " or access denied.");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Category toCategory(ResultSet resultSet) throws SQLException {
        return new Category(
                resultSet.getLong("id"),
                resultSet.getLong("user_id"),
                resultSet.getString("name"),
                CategoryType.valueOf(resultSet.getString("type"))
        );
    }
}
