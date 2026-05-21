package com.roombooking.dao;

import com.roombooking.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseDAO {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseDAO.class);

    protected Connection getConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }

    protected void closeQuietly(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception e) {
                    LOGGER.warn("Error closing resource: {}", r.getClass().getName(), e);
                }
            }
        }
    }
}
