package com.darts.core.service;

import com.darts.core.domain.SetAsideAllocation;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.domain.SetAsideApplication.Status;
import com.darts.core.repository.SetAsideAllocationRepository;
import com.darts.core.repository.SetAsideApplicationRepository;
import com.darts.core.service.impl.SetAsideAllocationServiceImpl;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

/**
 * Unit tests for {@link SetAsideAllocationServiceImpl}.
 *
 * <p>All Spring context dependencies are replaced with Mockito mocks so
 * tests run fast and in isolation.
 */
@ExtendWith(MockitoExtension.class)
class SetAsideAllocationServiceTest {

    @Mock
    private SetAsideAllocationRepository allocationRepository;

    @Mock
    private SetAsideApplicationRepository applicationRepository;

    @InjectMocks
    private SetAsideAllocationServiceImpl service;

    // ------------------------------------------------------------------
    // Fixtures
    // ------------------------------------------------------------------

    private SetAsideApplication draftApp;
    private SetAsideAllocation  allocation;

    @BeforeEach
    void setUp() {
        draftApp = new SetAsideApplication(
                "MBR-001",
                "First National Bank",
                new BigDecimal("500000.00"),
                new BigDecimal("10.0000"),
                LocalDate.now().getYear());

        allocation = new SetAsideAllocation(
                "AHP",
                "Affordable Housing Programme",
                new BigDecimal("50000.00"),
                new BigDecimal("10.0000"));
        // Wire allocation to its parent so service can check app status
        draftApp.addAllocation(allocation);
    }

    // ------------------------------------------------------------------
    // findById
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("returns allocation when found")
        void returnsWhenFound() {
            given(allocationRepository.findById(1L)).willReturn(Optional.of(allocation));

            Optional<SetAsideAllocation> result = service.findById(1L);

            assertThat(result).isPresent();
            assertThat(result.get().getProgrammeCode()).isEqualTo("AHP");
        }

        @Test
        @DisplayName("returns empty Optional when not found")
        void returnsEmptyWhenNotFound() {
            given(allocationRepository.findById(99L)).willReturn(Optional.empty());

            Optional<SetAsideAllocation> result = service.findById(99L);

            assertThat(result).isEmpty();
        }
    }

    // ------------------------------------------------------------------
    // findByApplicationId
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findByApplicationId")
    class FindByApplicationId {

        @Test
        @DisplayName("returns allocations ordered by programme code")
        void returnsOrderedAllocations() {
            given(allocationRepository.findByApplicationIdOrderByProgrammeCodeAsc(1L))
                    .willReturn(Collections.singletonList(allocation));

            List<SetAsideAllocation> result = service.findByApplicationId(1L);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getProgrammeCode()).isEqualTo("AHP");
        }

        @Test
        @DisplayName("returns empty list when application has no allocations")
        void returnsEmptyList() {
            given(allocationRepository.findByApplicationIdOrderByProgrammeCodeAsc(2L))
                    .willReturn(Collections.emptyList());

            List<SetAsideAllocation> result = service.findByApplicationId(2L);

            assertThat(result).isEmpty();
        }
    }

    // ------------------------------------------------------------------
    // findByProgrammeCode
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findByProgrammeCode")
    class FindByProgrammeCode {

        @Test
        @DisplayName("returns all allocations matching the programme code")
        void returnsMatchingAllocations() {
            given(allocationRepository.findByProgrammeCode("AHP"))
                    .willReturn(Collections.singletonList(allocation));

            List<SetAsideAllocation> result = service.findByProgrammeCode("AHP");

            assertThat(result).hasSize(1);
        }
    }

    // ------------------------------------------------------------------
    // sumAllocatedAmount
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("sumAllocatedAmount")
    class SumAllocatedAmount {

        @Test
        @DisplayName("returns sum from repository when allocations exist")
        void returnsSum() {
            given(allocationRepository.sumAllocatedAmountByApplicationId(1L))
                    .willReturn(new BigDecimal("50000.00"));

            BigDecimal result = service.sumAllocatedAmount(1L);

            assertThat(result).isEqualByComparingTo("50000.00");
        }

        @Test
        @DisplayName("returns ZERO when repository returns null (no allocations)")
        void returnsZeroWhenNull() {
            given(allocationRepository.sumAllocatedAmountByApplicationId(1L))
                    .willReturn(null);

            BigDecimal result = service.sumAllocatedAmount(1L);

            assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    // ------------------------------------------------------------------
    // updateAllocation
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("updateAllocation")
    class UpdateAllocation {

        @Test
        @DisplayName("updates mutable fields and saves")
        void updatesFieldsAndSaves() {
            given(allocationRepository.findById(1L)).willReturn(Optional.of(allocation));
            given(allocationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideAllocation result = service.updateAllocation(
                    1L, "CIP", "Community Investment Programme",
                    new BigDecimal("60000"), new BigDecimal("12"),
                    "Updated description");

            assertThat(result.getProgrammeCode()).isEqualTo("CIP");
            assertThat(result.getProgrammeName()).isEqualTo("Community Investment Programme");
            assertThat(result.getAllocatedAmount()).isEqualByComparingTo("60000");
            assertThat(result.getAllocationPercentage()).isEqualByComparingTo("12");
            assertThat(result.getDescription()).isEqualTo("Updated description");
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when allocation not found")
        void throwsWhenNotFound() {
            given(allocationRepository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.updateAllocation(
                    99L, "CIP", "CIP",
                    new BigDecimal("60000"), new BigDecimal("12"),
                    null))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("throws ValidationException when parent application is not DRAFT")
        void throwsWhenParentNotDraft() {
            SetAsideApplication submittedApp = new SetAsideApplication(
                    "MBR-002", "Second Bank",
                    new BigDecimal("250000"), new BigDecimal("5"),
                    LocalDate.now().getYear());
            submittedApp.setStatus(Status.SUBMITTED);

            SetAsideAllocation submittedAlloc = new SetAsideAllocation(
                    "AHP", "AHP", new BigDecimal("25000"), new BigDecimal("10"));
            submittedApp.addAllocation(submittedAlloc);

            given(allocationRepository.findById(5L)).willReturn(Optional.of(submittedAlloc));

            assertThatThrownBy(() -> service.updateAllocation(
                    5L, "CIP", "CIP",
                    new BigDecimal("25000"), new BigDecimal("10"),
                    null))
                    .isInstanceOf(ValidationException.class);
        }

        @Test
        @DisplayName("throws ValidationException for invalid percentage")
        void throwsForInvalidPercentage() {
            given(allocationRepository.findById(1L)).willReturn(Optional.of(allocation));

            assertThatThrownBy(() -> service.updateAllocation(
                    1L, "AHP", "AHP",
                    new BigDecimal("50000"), new BigDecimal("150"),
                    null))
                    .isInstanceOf(ValidationException.class);
        }

        @Test
        @DisplayName("throws ValidationException for zero allocated amount")
        void throwsForZeroAmount() {
            given(allocationRepository.findById(1L)).willReturn(Optional.of(allocation));

            assertThatThrownBy(() -> service.updateAllocation(
                    1L, "AHP", "AHP",
                    BigDecimal.ZERO, new BigDecimal("10"),
                    null))
                    .isInstanceOf(ValidationException.class);
        }
    }

    // ------------------------------------------------------------------
    // validateAllocationTotal
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("validateAllocationTotal")
    class ValidateAllocationTotal {

        @Test
        @DisplayName("returns true when allocated amount is within total")
        void returnsTrueWhenWithinTotal() {
            given(applicationRepository.findByIdWithAllocations(1L))
                    .willReturn(Optional.of(draftApp));
            given(allocationRepository.sumAllocatedAmountByApplicationId(1L))
                    .willReturn(new BigDecimal("400000"));

            // draftApp.totalAmount = 500 000, sum = 400 000 => valid
            assertThat(service.validateAllocationTotal(1L)).isTrue();
        }

        @Test
        @DisplayName("returns false when allocated amount exceeds total")
        void returnsFalseWhenExceedsTotal() {
            given(applicationRepository.findByIdWithAllocations(1L))
                    .willReturn(Optional.of(draftApp));
            given(allocationRepository.sumAllocatedAmountByApplicationId(1L))
                    .willReturn(new BigDecimal("600000"));

            // draftApp.totalAmount = 500 000, sum = 600 000 => invalid
            assertThat(service.validateAllocationTotal(1L)).isFalse();
        }

        @Test
        @DisplayName("returns true when no allocations exist (null sum)")
        void returnsTrueWhenNoAllocations() {
            given(applicationRepository.findByIdWithAllocations(1L))
                    .willReturn(Optional.of(draftApp));
            given(allocationRepository.sumAllocatedAmountByApplicationId(1L))
                    .willReturn(null);

            assertThat(service.validateAllocationTotal(1L)).isTrue();
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when application not found")
        void throwsWhenApplicationNotFound() {
            given(applicationRepository.findByIdWithAllocations(99L))
                    .willReturn(Optional.empty());

            assertThatThrownBy(() -> service.validateAllocationTotal(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
