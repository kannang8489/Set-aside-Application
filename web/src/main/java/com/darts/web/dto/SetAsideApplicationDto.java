package com.darts.web.dto;

import com.darts.core.domain.SetAsideApplication;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class SetAsideApplicationDto {
    private Long id;
    private String memberId;
    private String institutionName;
    private BigDecimal totalAmount;
    private BigDecimal setAsidePercentage;
    private Integer fiscalYear;
    private LocalDate submissionDate;
    private String status;
    private String notes;
    private List<SetAsideAllocationDto> allocations;
    private LocalDateTime createdAt;
    private Long fundingRoundId;
    private String fundingRoundName;

    public SetAsideApplicationDto() {}

    public SetAsideApplicationDto(SetAsideApplication entity) {
        this.id = entity.getId();
        this.memberId = entity.getMemberId();
        this.institutionName = entity.getInstitutionName();
        this.totalAmount = entity.getTotalAmount();
        this.setAsidePercentage = entity.getSetAsidePercentage();
        this.fiscalYear = entity.getFiscalYear();
        this.submissionDate = entity.getSubmissionDate();
        this.status = entity.getStatus().name();
        this.notes = entity.getNotes();
        this.allocations = entity.getAllocations().stream()
                .map(SetAsideAllocationDto::new)
                .collect(Collectors.toList());
        this.createdAt = entity.getCreatedAt();
        if (entity.getFundingRound() != null) {
            this.fundingRoundId   = entity.getFundingRound().getId();
            this.fundingRoundName = entity.getFundingRound().getName();
        }
    }

    // Accessors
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
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<SetAsideAllocationDto> getAllocations() { return allocations; }
    public void setAllocations(List<SetAsideAllocationDto> allocations) { this.allocations = allocations; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long getFundingRoundId() { return fundingRoundId; }
    public void setFundingRoundId(Long fundingRoundId) { this.fundingRoundId = fundingRoundId; }
    public String getFundingRoundName() { return fundingRoundName; }
    public void setFundingRoundName(String fundingRoundName) { this.fundingRoundName = fundingRoundName; }
}
