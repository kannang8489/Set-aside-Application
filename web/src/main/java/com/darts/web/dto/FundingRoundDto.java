package com.darts.web.dto;

import com.darts.core.domain.FundingRound;
import com.darts.core.domain.SetAsideApplication;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Data Transfer Object for {@link FundingRound}.
 *
 * <p>Exposes all round fields plus an optional nested list of reservation
 * summaries.  The {@code reservations} list is only populated when the
 * caller explicitly requests the detail view (to avoid N+1 responses on
 * the list endpoint).
 */
public class FundingRoundDto {

    private Long id;
    private String name;
    private Integer fiscalYear;
    private String description;
    private LocalDate openDate;
    private LocalDate closeDate;
    private BigDecimal totalBudget;
    private BigDecimal totalAllocated;
    private BigDecimal remainingBudget;
    private String status;
    private int reservationCount;
    private List<ReservationSummaryDto> reservations;

    public FundingRoundDto() {}

    /**
     * Constructs a DTO from a {@link FundingRound} entity — reservations list
     * is populated from the entity's loaded applications collection.
     *
     * @param entity the funding round entity (applications may or may not be loaded)
     */
    public FundingRoundDto(FundingRound entity) {
        this.id             = entity.getId();
        this.name           = entity.getName();
        this.fiscalYear     = entity.getFiscalYear();
        this.description    = entity.getDescription();
        this.openDate       = entity.getOpenDate();
        this.closeDate      = entity.getCloseDate();
        this.totalBudget    = entity.getTotalBudget();
        this.totalAllocated = entity.getTotalAllocated();
        this.remainingBudget = entity.getRemainingBudget();
        this.status         = entity.getStatus().name();

        // If applications were eagerly fetched, map them; otherwise use empty list
        List<SetAsideApplication> apps = entity.getApplications();
        this.reservationCount = apps.size();
        this.reservations = apps.stream()
            .map(ReservationSummaryDto::new)
            .collect(Collectors.toList());
    }

    /**
     * Constructs a lightweight list-view DTO without nested reservations.
     * Use this on the list endpoint to avoid loading child collections.
     *
     * @param entity the funding round entity
     * @param count  the pre-computed reservation count
     */
    public FundingRoundDto(FundingRound entity, int count) {
        this(entity);
        this.reservationCount = count;
        this.reservations = Collections.emptyList();
    }

    // ------------------------------------------------------------------
    // Nested DTO — reservation summary (one row in the table)
    // ------------------------------------------------------------------

    /**
     * Lightweight summary of a single reservation (application) for display
     * inside a funding round's reservation table.
     */
    public static class ReservationSummaryDto {
        private Long id;
        private String memberId;
        private String institutionName;
        private String projectName;
        private BigDecimal amountRequested;
        private String status;
        private String contactPerson;
        private LocalDate submittedAt;
        private String notes;

        public ReservationSummaryDto() {}

        public ReservationSummaryDto(SetAsideApplication app) {
            this.id               = app.getId();
            this.memberId         = app.getMemberId();
            this.institutionName  = app.getInstitutionName();
            this.amountRequested  = app.getTotalAmount();
            this.status           = app.getStatus().name();
            this.submittedAt      = app.getSubmissionDate();

            // Parse project name and contact person from the notes JSON blob
            // stored by the reservation wizard (reservationService.js buildPayload)
            String raw = app.getNotes();
            if (raw != null && raw.startsWith("{")) {
                this.projectName   = extractJsonField(raw, "projectName");
                String firstName   = extractJsonField(raw, "contactFirstName");
                String lastName    = extractJsonField(raw, "contactLastName");
                String title       = extractJsonField(raw, "contactTitle");
                this.contactPerson = buildContactPerson(firstName, lastName, title);
                this.notes         = extractJsonField(raw, "additionalNotes");
            } else {
                this.projectName   = null;
                this.contactPerson = null;
                this.notes         = raw;
            }
        }

        /** Minimal JSON field extractor — avoids pulling in a JSON library dependency. */
        private static String extractJsonField(String json, String field) {
            String key = "\"" + field + "\"";
            int idx = json.indexOf(key);
            if (idx < 0) return null;
            int colon = json.indexOf(':', idx + key.length());
            if (colon < 0) return null;
            int start = json.indexOf('"', colon + 1);
            if (start < 0) return null;
            int end = json.indexOf('"', start + 1);
            if (end < 0) return null;
            String value = json.substring(start + 1, end).trim();
            return value.isEmpty() ? null : value;
        }

        private static String buildContactPerson(String first, String last, String title) {
            StringBuilder sb = new StringBuilder();
            if (first != null) sb.append(first);
            if (last  != null) { if (sb.length() > 0) sb.append(' '); sb.append(last); }
            if (title != null) { if (sb.length() > 0) sb.append(" (").append(title).append(')'); }
            return sb.length() > 0 ? sb.toString() : null;
        }

        // Accessors
        public Long getId() { return id; }
        public String getMemberId() { return memberId; }
        public String getInstitutionName() { return institutionName; }
        public String getProjectName() { return projectName; }
        public BigDecimal getAmountRequested() { return amountRequested; }
        public String getStatus() { return status; }
        public String getContactPerson() { return contactPerson; }
        public LocalDate getSubmittedAt() { return submittedAt; }
        public String getNotes() { return notes; }
        public void setId(Long id) { this.id = id; }
        public void setMemberId(String memberId) { this.memberId = memberId; }
        public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }
        public void setAmountRequested(BigDecimal amountRequested) { this.amountRequested = amountRequested; }
        public void setStatus(String status) { this.status = status; }
        public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
        public void setSubmittedAt(LocalDate submittedAt) { this.submittedAt = submittedAt; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    // ------------------------------------------------------------------
    // FundingRoundDto accessors
    // ------------------------------------------------------------------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getFiscalYear() { return fiscalYear; }
    public void setFiscalYear(Integer fiscalYear) { this.fiscalYear = fiscalYear; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getOpenDate() { return openDate; }
    public void setOpenDate(LocalDate openDate) { this.openDate = openDate; }
    public LocalDate getCloseDate() { return closeDate; }
    public void setCloseDate(LocalDate closeDate) { this.closeDate = closeDate; }
    public BigDecimal getTotalBudget() { return totalBudget; }
    public void setTotalBudget(BigDecimal totalBudget) { this.totalBudget = totalBudget; }
    public BigDecimal getTotalAllocated() { return totalAllocated; }
    public void setTotalAllocated(BigDecimal totalAllocated) { this.totalAllocated = totalAllocated; }
    public BigDecimal getRemainingBudget() { return remainingBudget; }
    public void setRemainingBudget(BigDecimal remainingBudget) { this.remainingBudget = remainingBudget; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getReservationCount() { return reservationCount; }
    public void setReservationCount(int reservationCount) { this.reservationCount = reservationCount; }
    public List<ReservationSummaryDto> getReservations() { return reservations; }
    public void setReservations(List<ReservationSummaryDto> reservations) { this.reservations = reservations; }
}
