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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "set_aside_applications")
public class SetAsideApplication extends AuditableEntity {

    public enum Status {
        DRAFT,
        SUBMITTED,
        UNDER_REVIEW,
        APPROVED,
        REJECTED,
        WITHDRAWN
    }

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "set_aside_app_seq")
    @SequenceGenerator(name = "set_aside_app_seq", sequenceName = "set_aside_applications_id_seq", allocationSize = 50)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "member_id", nullable = false, length = 50)
    private String memberId;

    @Column(name = "institution_name", nullable = false, length = 255)
    private String institutionName;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "set_aside_percentage", nullable = false, precision = 7, scale = 4)
    private BigDecimal setAsidePercentage;

    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;

    @Column(name = "submission_date")
    private LocalDate submissionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.DRAFT;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funding_round_id")
    private FundingRound fundingRound;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SetAsideAllocation> allocations = new ArrayList<>();

    protected SetAsideApplication() {
    }

    public SetAsideApplication(String memberId, String institutionName, BigDecimal totalAmount,
                               BigDecimal setAsidePercentage, Integer fiscalYear) {
        this.memberId = memberId;
        this.institutionName = institutionName;
        this.totalAmount = totalAmount;
        this.setAsidePercentage = setAsidePercentage;
        this.fiscalYear = fiscalYear;
        this.status = Status.DRAFT;
    }

    public void addAllocation(SetAsideAllocation allocation) {
        if (allocation == null) return;
        this.allocations.add(allocation);
        allocation.setApplication(this);
    }

    public void removeAllocation(SetAsideAllocation allocation) {
        if (allocation == null) return;
        this.allocations.remove(allocation);
        if (allocation.getApplication() == this) {
            allocation.setApplication(null);
        }
    }

    public void clearAllocations() {
        for (SetAsideAllocation allocation : new ArrayList<>(allocations)) {
            removeAllocation(allocation);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getSetAsidePercentage() { return setAsidePercentage; }
    public void setSetAsidePercentage(BigDecimal setAsidePercentage) { this.setAsidePercentage = setAsidePercentage; }
    public Integer getFiscalYear() { return fiscalYear; }
    public void setFiscalYear(Integer fiscalYear) { this.fiscalYear = fiscalYear; }
    public LocalDate getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDate submissionDate) { this.submissionDate = submissionDate; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<SetAsideAllocation> getAllocations() { return Collections.unmodifiableList(allocations); }

    public FundingRound getFundingRound() { return fundingRound; }
    public void setFundingRound(FundingRound fundingRound) { this.fundingRound = fundingRound; }
}
