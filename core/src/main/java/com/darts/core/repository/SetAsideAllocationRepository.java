package com.darts.core.repository;

import com.darts.core.domain.SetAsideAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Spring Data JPA repository for {@link SetAsideAllocation} entities.
 *
 * <p>Supplementary query methods that operate on individual allocation
 * line items independently of their parent application.
 */
@Repository
public interface SetAsideAllocationRepository
        extends JpaRepository<SetAsideAllocation, Long> {

    /**
     * Returns all allocations belonging to the specified application,
     * ordered by programme code ascending.
     *
     * @param applicationId the parent application's primary key
     * @return list of allocations; may be empty, never {@code null}
     */
    List<SetAsideAllocation> findByApplicationIdOrderByProgrammeCodeAsc(
            Long applicationId);

    /**
     * Returns all allocations for a given programme code across all
     * applications.
     *
     * @param programmeCode the programme code to filter by
     * @return list of matching allocations
     */
    List<SetAsideAllocation> findByProgrammeCode(String programmeCode);

    /**
     * Calculates the sum of {@code allocatedAmount} for all allocations
     * belonging to a specific application.
     *
     * @param applicationId the parent application primary key
     * @return the total allocated amount, or {@code null} if none exist
     */
    @Query("SELECT SUM(al.allocatedAmount) "
         + "FROM SetAsideAllocation al "
         + "WHERE al.application.id = :applicationId")
    BigDecimal sumAllocatedAmountByApplicationId(
            @Param("applicationId") Long applicationId);
}
