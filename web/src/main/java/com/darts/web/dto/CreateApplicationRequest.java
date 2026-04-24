package com.darts.web.dto;

import java.math.BigDecimal;

public class CreateApplicationRequest {
    private String memberId;
    private String institutionName;
    private BigDecimal totalAmount;
    private BigDecimal setAsidePercentage;
    private Integer fiscalYear;
    private String notes;
    private Long fundingRoundId;
    private String projectName;

    // Accessors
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
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Long getFundingRoundId() { return fundingRoundId; }
    public void setFundingRoundId(Long fundingRoundId) { this.fundingRoundId = fundingRoundId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
}
