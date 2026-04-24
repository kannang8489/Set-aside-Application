package com.darts.core.service;

import com.darts.core.domain.SetAsideAllocation;
import com.darts.core.domain.SetAsideApplication;
import com.darts.core.domain.SetAsideApplication.Status;
import com.darts.core.repository.SetAsideAllocationRepository;
import com.darts.core.repository.SetAsideApplicationRepository;
import com.darts.core.service.impl.SetAsideApplicationServiceImpl;
import com.darts.metadata.exception.ApplicationException;
import com.darts.metadata.exception.ResourceNotFoundException;
import com.darts.metadata.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for {@link SetAsideApplicationServiceImpl}.
 *
 * <p>All Spring context dependencies are replaced with Mockito mocks so
 * tests run fast, in isolation, and without a database.
 */
@ExtendWith(MockitoExtension.class)
class SetAsideApplicationServiceTest {

    @Mock
    private SetAsideApplicationRepository applicationRepository;

    @Mock
    private SetAsideAllocationRepository allocationRepository;

    @InjectMocks
    private SetAsideApplicationServiceImpl service;

    // ------------------------------------------------------------------
    // Test fixtures
    // ------------------------------------------------------------------

    private SetAsideApplication draftApp;
    private SetAsideApplication submittedApp;

    @BeforeEach
    void setUp() {
        draftApp = new SetAsideApplication(
                "MBR-001",
                "First National Bank",
                new BigDecimal("500000.00"),
                new BigDecimal("10.0000"),
                LocalDate.now().getYear());
        // Inject synthetic id via reflection-free workaround: use save mock to return entity

        submittedApp = new SetAsideApplication(
                "MBR-002",
                "Second Credit Union",
                new BigDecimal("250000.00"),
                new BigDecimal("5.0000"),
                LocalDate.now().getYear());
        submittedApp.setStatus(Status.SUBMITTED);
        submittedApp.setSubmissionDate(LocalDate.now().minusDays(1));
    }

    // ------------------------------------------------------------------
    // findById
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("returns application when found")
        void returnsApplicationWhenFound() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));

            Optional<SetAsideApplication> result = service.findById(1L);

            assertThat(result).isPresent();
            assertThat(result.get().getMemberId()).isEqualTo("MBR-001");
        }

        @Test
        @DisplayName("returns empty Optional when not found")
        void returnsEmptyWhenNotFound() {
            given(applicationRepository.findById(99L)).willReturn(Optional.empty());

            Optional<SetAsideApplication> result = service.findById(99L);

            assertThat(result).isEmpty();
        }
    }

    // ------------------------------------------------------------------
    // findByIdWithAllocations
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findByIdWithAllocations")
    class FindByIdWithAllocations {

        @Test
        @DisplayName("delegates to repository eager-fetch method")
        void delegatesToRepositoryEagerFetch() {
            given(applicationRepository.findByIdWithAllocations(1L))
                    .willReturn(Optional.of(draftApp));

            Optional<SetAsideApplication> result = service.findByIdWithAllocations(1L);

            assertThat(result).isPresent();
            then(applicationRepository).should().findByIdWithAllocations(1L);
        }
    }

    // ------------------------------------------------------------------
    // findByMemberId
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findByMemberId")
    class FindByMemberId {

        @Test
        @DisplayName("returns ordered list from repository")
        void returnsOrderedList() {
            given(applicationRepository.findByMemberIdOrderByCreatedAtDesc("MBR-001"))
                    .willReturn(Collections.singletonList(draftApp));

            List<SetAsideApplication> result = service.findByMemberId("MBR-001");

            assertThat(result).hasSize(1);
        }
    }

    // ------------------------------------------------------------------
    // findByMemberIdAndFiscalYear
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findByMemberIdAndFiscalYear")
    class FindByMemberIdAndFiscalYear {

        @Test
        @DisplayName("returns applications for given member and year")
        void returnsApplications() {
            int year = LocalDate.now().getYear();
            given(applicationRepository.findByMemberIdAndFiscalYear("MBR-001", year))
                    .willReturn(Collections.singletonList(draftApp));

            List<SetAsideApplication> result = service.findByMemberIdAndFiscalYear("MBR-001", year);

            assertThat(result).hasSize(1);
        }
    }

    // ------------------------------------------------------------------
    // findByStatus
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("findByStatus")
    class FindByStatus {

        @Test
        @DisplayName("delegates to repository with status and pageable")
        void delegatesToRepository() {
            Pageable pageable = PageRequest.of(0, 20);
            Page<SetAsideApplication> page = new PageImpl<>(Collections.singletonList(draftApp));
            given(applicationRepository.findByStatus(Status.DRAFT, pageable)).willReturn(page);

            Page<SetAsideApplication> result = service.findByStatus(Status.DRAFT, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    // ------------------------------------------------------------------
    // hasActiveApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("hasActiveApplication")
    class HasActiveApplication {

        @Test
        @DisplayName("returns true when active application exists")
        void returnsTrueWhenActive() {
            given(applicationRepository.existsActiveApplicationForMemberAndYear(
                    "MBR-001", LocalDate.now().getYear())).willReturn(true);

            assertThat(service.hasActiveApplication("MBR-001", LocalDate.now().getYear())).isTrue();
        }

        @Test
        @DisplayName("returns false when no active application")
        void returnsFalseWhenNone() {
            given(applicationRepository.existsActiveApplicationForMemberAndYear(
                    "MBR-001", LocalDate.now().getYear())).willReturn(false);

            assertThat(service.hasActiveApplication("MBR-001", LocalDate.now().getYear())).isFalse();
        }
    }

    // ------------------------------------------------------------------
    // createApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("createApplication")
    class CreateApplication {

        @Test
        @DisplayName("saves and returns new DRAFT application")
        void savesNewDraftApplication() {
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.createApplication(
                    "MBR-001", "Test Bank",
                    new BigDecimal("100000.00"),
                    new BigDecimal("10.0000"),
                    LocalDate.now().getYear(),
                    "Initial notes", null, "Test Project");

            assertThat(result.getStatus()).isEqualTo(Status.DRAFT);
            assertThat(result.getMemberId()).isEqualTo("MBR-001");
            assertThat(result.getNotes()).contains("Initial notes");
            then(applicationRepository).should(times(1)).save(any());
        }

        @Test
        @DisplayName("throws ValidationException for negative percentage")
        void rejectsNegativePercentage() {
            assertThatThrownBy(() -> service.createApplication(
                    "MBR-001", "Test Bank",
                    new BigDecimal("100000.00"),
                    new BigDecimal("-1"),
                    LocalDate.now().getYear(),
                    null, null, null))
                    .isInstanceOf(ValidationException.class);
        }

        @Test
        @DisplayName("throws ValidationException for percentage above 100")
        void rejectsPercentageAbove100() {
            assertThatThrownBy(() -> service.createApplication(
                    "MBR-001", "Test Bank",
                    new BigDecimal("100000.00"),
                    new BigDecimal("101"),
                    LocalDate.now().getYear(),
                    null, null, null))
                    .isInstanceOf(ValidationException.class);
        }

        @Test
        @DisplayName("throws ValidationException for zero totalAmount")
        void rejectsZeroAmount() {
            assertThatThrownBy(() -> service.createApplication(
                    "MBR-001", "Test Bank",
                    BigDecimal.ZERO,
                    new BigDecimal("10"),
                    LocalDate.now().getYear(),
                    null, null, null))
                    .isInstanceOf(ValidationException.class);
        }

        @Test
        @DisplayName("throws ValidationException for invalid fiscal year")
        void rejectsInvalidFiscalYear() {
            assertThatThrownBy(() -> service.createApplication(
                    "MBR-001", "Test Bank",
                    new BigDecimal("100000.00"),
                    new BigDecimal("10"),
                    1900,
                    null, null, null))
                    .isInstanceOf(ValidationException.class);
        }
    }

    // ------------------------------------------------------------------
    // submitApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("submitApplication")
    class SubmitApplication {

        @Test
        @DisplayName("transitions DRAFT to SUBMITTED and records date")
        void transitionsDraftToSubmitted() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            LocalDate submitDate = LocalDate.of(2025, 1, 15);
            SetAsideApplication result = service.submitApplication(1L, submitDate);

            assertThat(result.getStatus()).isEqualTo(Status.SUBMITTED);
            assertThat(result.getSubmissionDate()).isEqualTo(submitDate);
        }

        @Test
        @DisplayName("uses today's date when submissionDate is null")
        void usesTodayWhenDateIsNull() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.submitApplication(1L, null);

            assertThat(result.getSubmissionDate()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("throws ApplicationException when status is not DRAFT")
        void throwsWhenNotDraft() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(submittedApp));

            assertThatThrownBy(() -> service.submitApplication(1L, LocalDate.now()))
                    .isInstanceOf(ApplicationException.class);
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when id not found")
        void throwsWhenNotFound() {
            given(applicationRepository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.submitApplication(99L, LocalDate.now()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    // ------------------------------------------------------------------
    // markUnderReview
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("markUnderReview")
    class MarkUnderReview {

        @Test
        @DisplayName("transitions SUBMITTED to UNDER_REVIEW")
        void transitionsToUnderReview() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.markUnderReview(2L);

            assertThat(result.getStatus()).isEqualTo(Status.UNDER_REVIEW);
        }

        @Test
        @DisplayName("throws ApplicationException when status is not SUBMITTED")
        void throwsWhenNotSubmitted() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));

            assertThatThrownBy(() -> service.markUnderReview(1L))
                    .isInstanceOf(ApplicationException.class);
        }
    }

    // ------------------------------------------------------------------
    // approveApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("approveApplication")
    class ApproveApplication {

        @Test
        @DisplayName("transitions SUBMITTED to APPROVED and records notes")
        void approvesSubmittedApplication() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.approveApplication(2L, "Looks good");

            assertThat(result.getStatus()).isEqualTo(Status.APPROVED);
            assertThat(result.getNotes()).isEqualTo("Looks good");
        }

        @Test
        @DisplayName("throws ApplicationException when application is DRAFT")
        void throwsWhenDraft() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));

            assertThatThrownBy(() -> service.approveApplication(1L, null))
                    .isInstanceOf(ApplicationException.class);
        }
    }

    // ------------------------------------------------------------------
    // rejectApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("rejectApplication")
    class RejectApplication {

        @Test
        @DisplayName("transitions SUBMITTED to REJECTED")
        void rejectsSubmittedApplication() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.rejectApplication(2L, "Insufficient docs");

            assertThat(result.getStatus()).isEqualTo(Status.REJECTED);
        }
    }

    // ------------------------------------------------------------------
    // withdrawApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("withdrawApplication")
    class WithdrawApplication {

        @Test
        @DisplayName("withdraws a DRAFT application")
        void withdrawsDraft() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.withdrawApplication(1L, "Changed mind");

            assertThat(result.getStatus()).isEqualTo(Status.WITHDRAWN);
        }

        @Test
        @DisplayName("withdraws a SUBMITTED application")
        void withdrawsSubmitted() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.withdrawApplication(2L, null);

            assertThat(result.getStatus()).isEqualTo(Status.WITHDRAWN);
        }

        @Test
        @DisplayName("throws ApplicationException when application is APPROVED")
        void throwsWhenApproved() {
            SetAsideApplication approvedApp = new SetAsideApplication(
                    "MBR-003", "Third Savings",
                    new BigDecimal("75000"), new BigDecimal("8"),
                    LocalDate.now().getYear());
            approvedApp.setStatus(Status.APPROVED);
            given(applicationRepository.findById(3L)).willReturn(Optional.of(approvedApp));

            assertThatThrownBy(() -> service.withdrawApplication(3L, null))
                    .isInstanceOf(ApplicationException.class);
        }
    }

    // ------------------------------------------------------------------
    // updateApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("updateApplication")
    class UpdateApplication {

        @Test
        @DisplayName("updates mutable fields of a DRAFT application")
        void updatesDraftFields() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.updateApplication(
                    1L, "Updated Bank",
                    new BigDecimal("600000"),
                    new BigDecimal("15"),
                    LocalDate.now().getYear(),
                    "Updated notes");

            assertThat(result.getInstitutionName()).isEqualTo("Updated Bank");
            assertThat(result.getTotalAmount()).isEqualByComparingTo("600000");
            assertThat(result.getSetAsidePercentage()).isEqualByComparingTo("15");
        }

        @Test
        @DisplayName("throws ApplicationException when application is not DRAFT")
        void throwsWhenNotDraft() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));

            assertThatThrownBy(() -> service.updateApplication(
                    2L, "Name",
                    new BigDecimal("100000"),
                    new BigDecimal("10"),
                    LocalDate.now().getYear(),
                    null))
                    .isInstanceOf(ApplicationException.class);
        }
    }

    // ------------------------------------------------------------------
    // addAllocation
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("addAllocation")
    class AddAllocation {

        @Test
        @DisplayName("adds allocation to DRAFT application")
        void addsAllocationToDraft() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));
            given(applicationRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

            SetAsideApplication result = service.addAllocation(
                    1L, "AHP", "Affordable Housing Programme",
                    new BigDecimal("50000"), new BigDecimal("10"),
                    "AHP allocation");

            assertThat(result.getAllocations()).hasSize(1);
            assertThat(result.getAllocations().get(0).getProgrammeCode()).isEqualTo("AHP");
        }

        @Test
        @DisplayName("throws ApplicationException when application is SUBMITTED")
        void throwsWhenNotDraft() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));

            assertThatThrownBy(() -> service.addAllocation(
                    2L, "AHP", "AHP",
                    new BigDecimal("50000"), new BigDecimal("10"),
                    null))
                    .isInstanceOf(ApplicationException.class);
        }

        @Test
        @DisplayName("throws ValidationException for zero allocatedAmount")
        void rejectsZeroAllocatedAmount() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));

            assertThatThrownBy(() -> service.addAllocation(
                    1L, "AHP", "AHP",
                    BigDecimal.ZERO, new BigDecimal("10"),
                    null))
                    .isInstanceOf(ValidationException.class);
        }
    }

    // ------------------------------------------------------------------
    // removeAllocation
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("removeAllocation")
    class RemoveAllocation {

        @Test
        @DisplayName("throws ResourceNotFoundException when allocation not on application")
        void throwsWhenAllocationNotFound() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));

            // draftApp has no allocations, so id 99 won't be found
            assertThatThrownBy(() -> service.removeAllocation(1L, 99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("throws ApplicationException when application is SUBMITTED")
        void throwsWhenNotDraft() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));

            assertThatThrownBy(() -> service.removeAllocation(2L, 1L))
                    .isInstanceOf(ApplicationException.class);
        }
    }

    // ------------------------------------------------------------------
    // deleteApplication
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("deleteApplication")
    class DeleteApplication {

        @Test
        @DisplayName("deletes DRAFT application")
        void deletesDraftApplication() {
            given(applicationRepository.findById(1L)).willReturn(Optional.of(draftApp));

            service.deleteApplication(1L);

            then(applicationRepository).should().delete(draftApp);
        }

        @Test
        @DisplayName("throws ApplicationException when application is SUBMITTED")
        void throwsWhenNotDraft() {
            given(applicationRepository.findById(2L)).willReturn(Optional.of(submittedApp));

            assertThatThrownBy(() -> service.deleteApplication(2L))
                    .isInstanceOf(ApplicationException.class);
            then(applicationRepository).should(never()).delete(any(SetAsideApplication.class));
        }
    }
}
