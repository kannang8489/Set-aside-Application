package com.darts.web.dto;

import java.math.BigDecimal;

public class CreateAllocationRequest {
    private String programmeCode;
    private String programmeName;
    private BigDecimal allocatedAmount;
    private BigDecimal allocationPercentage;
    private String description;

    // Accessors
    public String getProgrammeCode() { return programmeCode; }
    public void setProgrammeCode(String programmeCode) { this.programmeCode = programmeCode; }
    public String getProgrammeName() { return programmeName; }
    public void setProgrammeName(String programmeName) { this.programmeName = programmeName; }
    public BigDecimal getAllocatedAmount() { return allocatedAmount; }
    public void setAllocatedAmount(BigDecimal allocatedAmount) { this.allocatedAmount = allocatedAmount; }
    public BigDecimal getAllocationPercentage() { return allocationPercentage; }
    public void setAllocationPercentage(BigDecimal allocationPercentage) { this.allocationPercentage = allocationPercentage; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
