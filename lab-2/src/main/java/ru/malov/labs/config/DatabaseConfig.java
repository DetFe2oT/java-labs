package ru.malov.labs.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.util.Properties;

public final class DatabaseConfig {

    private final String url;
    private final String user;
    private final String password;
    private final String schema;

    private DatabaseConfig(Properties properties) {
        url = setting(properties, "db.url", "DB_URL");
        user = setting(properties, "db.user", "DB_USER");
        password = setting(properties, "db.password", "DB_PASSWORD");
        schema = setting(properties, "db.schema", "DB_SCHEMA");
        if (!schema.matches("[a-z_][a-z0-9_]{0,62}") || schema.equals("public")) {
            throw new IllegalArgumentException("DB_SCHEMA: используйте собственную схему из строчных латинских букв, цифр и _");
        }
    }

    public static DatabaseConfig load() {
        Properties properties = new Properties();
        try (var input = DatabaseConfig.class.getResourceAsStream("/application.properties")) {
            if (input == null) {
                throw new IllegalStateException("В ресурсах отсутствует application.properties");
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось прочитать application.properties", exception);
        }
        return new DatabaseConfig(properties);
    }

    public HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(5);
        config.setConnectionTimeout(5000);
        return new HikariDataSource(config);
    }

    public String getSchema() {
        return schema;
    }

    private static String setting(Properties properties, String key, String environmentVariable) {
        String value = System.getenv(environmentVariable);
        if (value == null) {
            value = properties.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Не задан параметр " + key + " (" + environmentVariable + ")");
        }
        return value;
    }
}
