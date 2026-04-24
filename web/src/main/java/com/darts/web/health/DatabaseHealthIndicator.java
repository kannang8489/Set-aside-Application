package com.darts.web.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Component("database")
public class DatabaseHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(DatabaseHealthIndicator.class);
    private final DataSource dataSource;

    public DatabaseHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        log.debug("Running database health check");
        try (Connection connection = dataSource.getConnection()) {
            boolean valid = connection.isValid(2);
            if (valid) {
                String dbUrl     = connection.getMetaData().getURL();
                String dbProduct = connection.getMetaData().getDatabaseProductName();
                String dbVersion = connection.getMetaData().getDatabaseProductVersion();
                return Health.up()
                        .withDetail("database", dbProduct)
                        .withDetail("version", dbVersion)
                        .withDetail("url", sanitizeUrl(dbUrl))
                        .withDetail("status", "Connection valid")
                        .build();
            } else {
                return Health.down().withDetail("status", "Connection invalid").build();
            }
        } catch (SQLException ex) {
            log.error("Database health check failed: {}", ex.getMessage());
            return Health.down(ex)
                    .withDetail("status", "Connection failed")
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }

    private String sanitizeUrl(String url) {
        if (url == null) return "unknown";
        return url.replaceAll("(?i)(password|passwd|pwd)=[^&]*", "$1=***");
    }
}
