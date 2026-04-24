package com.darts.core.service;

import com.darts.core.domain.FundingRound;
import com.darts.core.domain.SetAsideApplication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Primary port (inbound) for all use-cases that operate on
 * {@link FundingRound} aggregates.
 *
 * <p>Follows the same Hexagonal Architecture pattern as
 * {@link SetAsideApplicationService}: this interface belongs to the
 * {@code core} module with zero web-layer dependencies.
 */
public interface FundingRoundService {

    // ------------------------------------------------------------------
    // Queries (read-only)
    // ------------------------------------------------------------------

    /**
     * Returns all funding rounds ordered by fiscal year descending.
     *
     * @return list of all rounds; never {@code null}
     */
    List<FundingRound> findAll();

    /**
     * Finds a single funding round by its primary key.
     *
     * @param id funding round primary key
     * @return an {@link Optional} with the round, or empty if not found
     */
    Optional<FundingRound> findById(Long id);

    /**
     * Finds a single funding round with all its associated applications
     * eagerly loaded (avoids N+1 selects for the detail view).
     *
     * @param id funding round primary key
     * @return an {@link Optional} containing the round with applications, or empty
     */
    Optional<FundingRound> findByIdWithApplications(Long id);

    /**
     * Returns all rounds with the given status.
     *
     * @param status the status to filter by
     * @return list of matching rounds; may be empty, never {@code null}
     */
    List<FundingRound> findByStatus(FundingRound.Status status);

    /**
     * Returns all reservations (applications) belonging to the given funding round.
     *
     * @param fundingRoundId funding round primary key
     * @return list of applications; may be empty, never {@code null}
     */
    List<SetAsideApplication> getReservationsForRound(Long fundingRoundId);

    // ------------------------------------------------------------------
    // Commands (mutating)
    // ------------------------------------------------------------------

    /**
     * Creates and persists a new funding round in {@code UPCOMING} status.
     *
     * @param name        display name of the round
     * @param fiscalYear  four-digit fiscal year
     * @param description optional description text; may be {@code null}
     * @param openDate    date the round opens; may be {@code null} if not yet decided
     * @param closeDate   date the round closes; may be {@code null}
     * @param totalBudget total budget amount in USD
     * @return the persisted funding round with its generated id
     */
    FundingRound createRound(String name, Integer fiscalYear, String description,
                             LocalDate openDate, LocalDate closeDate, BigDecimal totalBudget);

    /**
     * Transitions a funding round to {@code OPEN} status.
     *
     * @param id funding round primary key
     * @return the updated round
     */
    FundingRound openRound(Long id);

    /**
     * Transitions a funding round to {@code CLOSED} status.
     *
     * @param id funding round primary key
     * @return the updated round
     */
    FundingRound closeRound(Long id);
}
