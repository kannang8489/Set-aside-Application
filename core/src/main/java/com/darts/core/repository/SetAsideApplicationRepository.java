package com.darts.core.repository;

import com.darts.core.domain.SetAsideApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link SetAsideApplication} entities.
 *
 * <p>Provides CRUD operations via {@link JpaRepository} and additional
 * domain-specific query methods for common access patterns.
 *
 * <p>Also extends {@link JpaSpecificationExecutor} to support dynamic
 * Specification-based filtering and pagination for large datasets without
 * N+1 issues.
 *
 * <p>The implementation is generated at runtime by Spring Data JPA — no
 * concrete implementation class is required.
 */
@Repository
public interface SetAsideApplicationRepository
        extends JpaRepository<SetAsideApplication, Long>,
                JpaSpecificationExecutor<SetAsideApplication> {

    /**
     * Returns all applications belonging to the given member, ordered by
     * creation timestamp descending (most recent first).
     *
     * @param memberId the member identifier to filter by
     * @return list of matching applications; may be empty, never {@code null}
     */
    List<SetAsideApplication> findByMemberIdOrderByCreatedAtDesc(String memberId);

    /**
     * Returns a page of applications with the given lifecycle status.
     *
     * @param status   the status to filter by
     * @param pageable pagination and sort parameters
     * @return a page of matching applications
     */
    Page<SetAsideApplication> findByStatus(
            SetAsideApplication.Status status, Pageable pageable);

    /**
     * Checks if any application (including DRAFT) exists for the given member and fiscal year.
     *
     * @param memberId   the member identifier
     * @param fiscalYear the fiscal year
     * @return true if an application exists
     */
    boolean existsByMemberIdAndFiscalYear(String memberId, Integer fiscalYear);

    /**
     * Returns all applications for a specific member and fiscal year.
     *
     * @param memberId   the member identifier
     * @param fiscalYear the four-digit fiscal year
     * @return list of matching applications; may be empty, never {@code null}
     */
    List<SetAsideApplication> findByMemberIdAndFiscalYear(
            String memberId, Integer fiscalYear);

    /**
     * Checks whether at least one application exists for the given member
     * in the given fiscal year with a non-DRAFT status.
     *
     * @param memberId   the member identifier
     * @param fiscalYear the fiscal year to check
     * @return {@code true} if a submitted/reviewed/approved application exists
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END "
         + "FROM SetAsideApplication a "
         + "WHERE a.memberId = :memberId "
         + "  AND a.fiscalYear = :fiscalYear "
         + "  AND a.status NOT IN (com.darts.core.domain.SetAsideApplication.Status.DRAFT, com.darts.core.domain.SetAsideApplication.Status.REJECTED, com.darts.core.domain.SetAsideApplication.Status.WITHDRAWN)")
    boolean existsActiveApplicationForMemberAndYear(
            @Param("memberId") String memberId,
            @Param("fiscalYear") Integer fiscalYear);

    /**
     * Fetches a single application together with its allocations in one
     * query, avoiding N+1 selects when the caller needs both.
     *
     * @param id the application primary key
     * @return an {@link Optional} containing the application with its
     *         allocations eagerly loaded, or empty if not found
     */
    @Query("SELECT a FROM SetAsideApplication a "
         + "LEFT JOIN FETCH a.allocations "
         + "WHERE a.id = :id")
    Optional<SetAsideApplication> findByIdWithAllocations(@Param("id") Long id);

    /**
     * Returns all applications associated with the given funding round,
     * ordered by creation timestamp descending (most recent first).
     *
     * @param fundingRoundId the funding round primary key
     * @return list of matching applications; may be empty, never {@code null}
     */
    List<SetAsideApplication> findByFundingRoundIdOrderByCreatedAtDesc(Long fundingRoundId);
}
