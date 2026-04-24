package com.darts.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Application entry-point for the Set-Aside Application.
 *
 * <p>{@code scanBasePackages} ensures component-scanning covers both the
 * {@code web} and {@code core} modules.
 *
 * <p>{@link EnableJpaRepositories} and {@link EntityScan} are explicit so
 * Spring Data can discover repositories and entities across modules.
 *
 * <p>{@link EnableJpaAuditing} activates automatic population of
 * {@code @CreatedDate}, {@code @LastModifiedDate}, {@code @CreatedBy}
 * and {@code @LastModifiedBy} fields.
 */
@SpringBootApplication(scanBasePackages = "com.darts")
@EnableJpaRepositories(basePackages = "com.darts.core.repository")
@EntityScan(basePackages = "com.darts.core.domain")
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class SetAsideApplication {

    public static void main(String[] args) {
        SpringApplication.run(SetAsideApplication.class, args);
    }

    /**
     * Provides the currently authenticated username for JPA auditing fields.
     * Falls back to "system" when no authentication context is available
     * (e.g. during Flyway migrations or scheduled jobs).
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()
                    && !"anonymousUser".equals(auth.getPrincipal())) {
                return Optional.of(auth.getName());
            }
            return Optional.of("system");
        };
    }
}
