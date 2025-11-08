package ru.itis.utils;

public class DatabaseInitializer {

    public static final String CREATE_USER_ACCOUNT_LINK_QUERY = """
            CREATE TABLE user_account_link (
                user_id BIGINT NOT NULL,
                account_id BIGINT NOT NULL,
                
                PRIMARY KEY (user_id, account_id),
                
                FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                FOREIGN KEY (account_id) REFERENCES account(id) ON DELETE CASCADE
            );
            """;
}
