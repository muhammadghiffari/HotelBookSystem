package com.roombooking.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DatabaseConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConfig.class);

    private static final String JDBC_URL = ConfigLoader.getProperty("db.url", 
        "jdbc:postgresql://localhost:5432/roombooking"); // Best practice: Never hardcode sensitive credentials in source code.

    private static final HikariDataSource DATA_SOURCE;

    static {
        LOGGER.info("Initializing HikariCP connection pool...");
        try {
            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(JDBC_URL);
            cfg.setMaximumPoolSize(ConfigLoader.getIntProperty("db.pool.max_size", 10));
            cfg.setMinimumIdle(ConfigLoader.getIntProperty("db.pool.min_idle", 2));
            cfg.setConnectionTimeout(30_000);
            cfg.setIdleTimeout(600_000);
            cfg.setMaxLifetime(1_800_000);
            cfg.addDataSourceProperty("cachePrepStmts",        "true");
            cfg.addDataSourceProperty("prepStmtCacheSize",     "250");
            cfg.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            DATA_SOURCE = new HikariDataSource(cfg);
            LOGGER.info("HikariCP connection pool initialized successfully.");

            runFlyway();
        } catch (Exception e) {
            LOGGER.error("Failed to initialize database configuration", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    private static void runFlyway() {
        LOGGER.info("Running Flyway migrations...");
        try {
            Flyway flyway = Flyway.configure()
                .dataSource(DATA_SOURCE)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
            flyway.migrate();
            LOGGER.info("Flyway migrations completed successfully.");
        } catch (Exception e) {
            LOGGER.error("Flyway migration failed", e);
            throw new RuntimeException("Database migration failed", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    public static void shutdown() {
        if (DATA_SOURCE != null && !DATA_SOURCE.isClosed()) {
            LOGGER.info("Shutting down HikariCP connection pool...");
            DATA_SOURCE.close();
            LOGGER.info("HikariCP connection pool shut down.");
        }
    }

    private DatabaseConfig() {}
}
