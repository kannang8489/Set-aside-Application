package com.darts.core.service;

import com.darts.core.domain.SetAsideAllocation;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Primary port (inbound) for use-cases that operate directly on
 * individual {@link SetAsideAllocation} line items.
 *
 * <p>Follows Hexagonal Architecture: this interface is part of the
 * {@code core} module and carries no dependency on Spring MVC, the
 * persistence layer, or any web framework.  Transaction management is
 * applied by the concrete implementation in {@code impl}.
 */
public interface SetAsideAllocationService {

    // ------------------------------------------------------------------
    // Queries
    // ------------------------------------------------------------------

    /**
     * Retrieves a single allocation by its primary key.
     *
     * @param id allocation primary key
     * @return an {@link Optional} containing the allocation, or empty
     */
    Optional<SetAsideAllocation> findById(Long id);

    /**
     * Returns all allocations for a given application, ordered by
     * programme code ascending.
     *
     * @param applicationId parent application primary key
     * @return list of allocations; may be empty, never {@code null}
     */
    List<SetAsideAllocation> findByApplicationId(Long applicationId);

    /**
     * Returns all allocations for a given programme code across all
     * applications.
     *
     * @param programmeCode the programme code to filter by
     * @return list of allocations; may be empty, never {@code null}
     */
    List<SetAsideAllocation> findByProgrammeCode(String programmeCode);

    /**
     * Calculates the sum of allocated amounts for all allocations that
     * belong to the specified application.
     *
     * @param applicationId parent application primary key
     * @return total allocated amount, or {@link BigDecimal#ZERO} if none
     */
    BigDecimal sumAllocatedAmount(Long applicationId);

    // ------------------------------------------------------------------
    // Commands
    // ------------------------------------------------------------------

    /**
     * Updates the mutable fields of an existing allocation.
     * The parent application must be in DRAFT status.
     *
     * @param id                   allocation primary key
     * @param programmeCode        updated programme code
     * @param programmeName        updated programme name
     * @param allocatedAmount      updated allocated amount
     * @param allocationPercentage updated allocation percentage
     * @param description          updated description (may be {@code null})
     * @return the persisted, updated allocation
     */
    SetAsideAllocation updateAllocation(Long id,
                                        String programmeCode,
                                        String programmeName,
                                        BigDecimal allocatedAmount,
                                        BigDecimal allocationPercentage,
                                        String description);

    /**
     * Validates that the sum of all allocations for the given application
     * does not exceed the application's total amount.
     *
     * @param applicationId parent application primary key
     * @return {@code true} if allocations are within bounds
     */
    boolean validateAllocationTotal(Long applicationId);
}
