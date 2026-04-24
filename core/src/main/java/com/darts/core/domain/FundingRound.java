package com.darts.core.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a funding round for the set-aside program.
 *
 * <p>A funding round covers one fiscal-year cycle and acts as the parent
 * container for all member reservations ({@link SetAsideApplication}) submitted
 * during that period.  Rounds progress through the lifecycle:
 * {@code UPCOMING → OPEN → CLOSED | CANCELLED}.
 *
 * <p>This entity owns the one-to-many relationship with {@link SetAsideApplication};
 * applications reference a round via {@code funding_round_id}.
 */
@Entity
@Table(name = "funding_rounds")
public class FundingRound extends AuditableEntity {

    // ------------------------------------------------------------------
    // Status enum
    // ------------------------------------------------------------------

    public enum Status {
        /** Round not yet open for submissions. */
        UPCOMING,
        /** Round is accepting new reservations. */
        OPEN,
        /** Round submission period has ended; no new reservations accepted. */
        CLOSED,
        /** Round was cancelled before or during the open period. */
        CANCELLED
    }

    // ------------------------------------------------------------------
    // Fields
    // ------------------------------------------------------------------

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "funding_round_seq")
    @SequenceGenerator(name = "funding_round_seq", sequenceName = "funding_rounds_id_seq", allocationSize = 10)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "open_date")
    private LocalDate openDate;

    @Column(name = "close_date")
    private LocalDate closeDate;

    @Column(name = "total_budget", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalBudget = BigDecimal.ZERO;

    @Column(name = "total_allocated", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAllocated = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.UPCOMING;

    @OneToMany(mappedBy = "fundingRound", fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    private List<SetAsideApplication> applications = new ArrayList<>();

    // ------------------------------------------------------------------
    // Constructors
    // ------------------------------------------------------------------

    protected FundingRound() {
    }

    /**
     * Creates a new funding round with the minimum required fields.
     *
     * @param name       display name of the round (e.g. "FY 2025 Set-Aside Program")
     * @param fiscalYear four-digit fiscal year
     * @param openDate   date the round opens for reservations
     * @param closeDate  date the round closes for reservations
     * @param totalBudget total budget allocated to this round in USD
     */
    public FundingRound(String name, Integer fiscalYear, LocalDate openDate,
                        LocalDate closeDate, BigDecimal totalBudget) {
        this.name = name;
        this.fiscalYear = fiscalYear;
        this.openDate = openDate;
        this.closeDate = closeDate;
        this.totalBudget = totalBudget != null ? totalBudget : BigDecimal.ZERO;
        this.status = Status.UPCOMING;
    }

    // ------------------------------------------------------------------
    // Business helpers
    // ------------------------------------------------------------------

    /**
     * Adds a reservation application to this round.
     *
     * @param application the application to associate
     */
    public void addApplication(SetAsideApplication application) {
        if (application == null) return;
        applications.add(application);
        application.setFundingRound(this);
    }

    /**
     * Computes the remaining unallocated budget.
     *
     * @return {@code totalBudget - totalAllocated}, never negative
     */
    public BigDecimal getRemainingBudget() {
        BigDecimal remaining = totalBudget.subtract(totalAllocated);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    // ------------------------------------------------------------------
    // Accessors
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

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public List<SetAsideApplication> getApplications() {
        return Collections.unmodifiableList(applications);
    }
}
