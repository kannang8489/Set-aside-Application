package com.darts.core.repository;

import com.darts.core.domain.FundingRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link FundingRound} entities.
 *
 * <p>Provides CRUD operations and domain-specific query methods for
 * the funding rounds lifecycle.  Implementation is generated at runtime
 * by Spring Data JPA — no concrete class is required.
 */
@Repository
public interface FundingRoundRepository extends JpaRepository<FundingRound, Long> {

    /**
     * Returns all funding rounds ordered by fiscal year descending (most recent first).
     *
     * @return list of all rounds; never {@code null}
     */
    List<FundingRound> findAllByOrderByFiscalYearDesc();

    /**
     * Returns all rounds that match the given status, ordered by fiscal year descending.
     *
     * @param status the round status to filter by
     * @return list of matching rounds; may be empty, never {@code null}
     */
    List<FundingRound> findByStatusOrderByFiscalYearDesc(FundingRound.Status status);

    /**
     * Fetches a single round together with all its associated applications
     * in one query to avoid N+1 selects when the detail view is needed.
     *
     * @param id the funding round primary key
     * @return an {@link Optional} containing the round with applications loaded,
     *         or empty if not found
     */
    @Query("SELECT r FROM FundingRound r LEFT JOIN FETCH r.applications WHERE r.id = :id")
    Optional<FundingRound> findByIdWithApplications(@Param("id") Long id);

    /**
     * Checks whether a funding round already exists for the given fiscal year.
     *
     * @param fiscalYear the four-digit fiscal year
     * @return {@code true} if a round exists for that year
     */
    boolean existsByFiscalYear(Integer fiscalYear);
}
