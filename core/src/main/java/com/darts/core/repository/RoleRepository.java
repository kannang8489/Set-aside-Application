package com.darts.core.repository;

import com.darts.core.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Role} entities.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * Finds a role by its name.
     *
     * @param name role name, e.g. {@code ROLE_USER}
     * @return an Optional containing the role, or empty if not found
     */
    Optional<Role> findByName(String name);
}
