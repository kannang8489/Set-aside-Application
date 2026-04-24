package com.darts.web.health;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.HttpURLConnection;
import java.net.URL;

@Component("externalService")
public class ExternalServiceHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(ExternalServiceHealthIndicator.class);
    private static final int CONNECT_TIMEOUT_MS = 3_000;
    private static final int READ_TIMEOUT_MS    = 3_000;

    private final String externalServiceUrl;
    private final String externalServiceName;

    public ExternalServiceHealthIndicator(
            @Value("${app.health.external-service.url:http://localhost:8080/actuator/health/db}") String externalServiceUrl,
            @Value("${app.health.external-service.name:Database Check}") String externalServiceName) {
        this.externalServiceUrl  = externalServiceUrl;
        this.externalServiceName = externalServiceName;
    }

    @Override
    public Health health() {
        log.debug("Running external-service health check for '{}' at {}", externalServiceName, externalServiceUrl);
        HttpURLConnection connection = null;
        try {
            URL url = new URL(externalServiceUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);

            int responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                return Health.up()
                        .withDetail("service", externalServiceName)
                        .withDetail("url", externalServiceUrl)
                        .withDetail("httpStatus", responseCode)
                        .build();
            } else {
                return Health.down()
                        .withDetail("service", externalServiceName)
                        .withDetail("httpStatus", responseCode)
                        .withDetail("status", "Non-2xx response")
                        .build();
            }
        } catch (Exception ex) {
            log.error("External service '{}' health check failed: {}", externalServiceName, ex.getMessage());
            return Health.down(ex)
                    .withDetail("service", externalServiceName)
                    .withDetail("error", ex.getMessage())
                    .build();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
