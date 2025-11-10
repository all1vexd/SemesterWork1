package ru.itis.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseInitializer {

    public static final String[] CREATE_TABLES_QUERIES = {
            """
            CREATE TABLE IF NOT EXISTS users (
            id BIGSERIAL PRIMARY KEY,
            email VARCHAR(100) NOT NULL UNIQUE,
            password_hash VARCHAR(512) NOT NULL,
            salt VARCHAR(50) NOT NULL,
            full_name VARCHAR(255) NOT NULL,
            registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS account (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                name VARCHAR(255) NOT NULL,
                currency VARCHAR(10) NOT NULL,
                initial_balance DECIMAL(19, 4) NOT NULL
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS category (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                name VARCHAR(255) NOT NULL,
                type VARCHAR(10) NOT NULL CHECK (type IN ('INCOME', 'EXPENSE'))
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS transaction (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                account_id BIGINT NOT NULL REFERENCES account(id),
                category_id BIGINT NOT NULL REFERENCES category(id),
                amount DECIMAL(19,4) NOT NULL,
                transaction_date TIMESTAMP NOT NULL,
                description TEXT
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS budget (
                id BIGSERIAL PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                category_id BIGINT NOT NULL REFERENCES category(id),
                limit_amount DECIMAL(19,4) NOT NULL,
                start_date TIMESTAMP NOT NULL,
                end_date TIMESTAMP NOT NULL
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS user_account_link (
                user_id BIGINT NOT NULL,
                account_id BIGINT NOT NULL,
                PRIMARY KEY (user_id, account_id),
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE
            );
            """,

            """
            CREATE TABLE IF NOT EXISTS sessions (
                session_id VARCHAR(50) PRIMARY KEY,
                user_id BIGINT NOT NULL REFERENCES users(id),
                expire_at TIMESTAMP NOT NULL
            );
            """
    };


    public static void initDatabase() {
        Properties props = new Properties();
        try (InputStream inputStream = DatabaseInitializer.class.getResourceAsStream("/application.properties")) {
            if (inputStream == null) {
                throw new RuntimeException("application.properties not found");
            }
            props.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        try (Connection connection = DriverManager.getConnection(props.getProperty("url"), props);
             Statement statement = connection.createStatement()) {
            for (String query : CREATE_TABLES_QUERIES) {
                try {
                    statement.executeUpdate(query);
                    System.out.println("Table created successfully");
                } catch (SQLException e) {
                    System.err.println("Table creation failed: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
