package com.darts.core.repository;

import com.darts.core.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link AppUser} entities.
 *
 * <p>Used by Spring Security's {@code UserDetailsService} to load
 * user credentials from PostgreSQL during authentication.
 */
@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /**
     * Looks up a user by their unique username / e-mail.
     *
     * @param username the login identifier
     * @return Optional containing the user, or empty if not found
     */
    Optional<AppUser> findByUsername(String username);

    /**
     * Checks whether a user with the given username already exists.
     *
     * @param username the login identifier to check
     * @return {@code true} if a user with that username exists
     */
    boolean existsByUsername(String username);
}
