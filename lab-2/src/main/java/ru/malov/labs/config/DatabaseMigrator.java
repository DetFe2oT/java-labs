package ru.malov.labs.config;

import org.flywaydb.core.Flyway;

import javax.sql.DataSource;

public final class DatabaseMigrator {

    private DatabaseMigrator() {
    }

    public static void migrate(DataSource dataSource, String schema) {
        Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .defaultSchema(schema)
                .locations("classpath:db/migration")
                // Для БД, созданной предыдущей версией лабораторной без Flyway.
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load()
                .migrate();
    }
}
