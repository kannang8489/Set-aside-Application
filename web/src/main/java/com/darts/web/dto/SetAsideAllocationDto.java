package com.darts.web.dto;

import com.darts.core.domain.SetAsideAllocation;
import java.math.BigDecimal;

public class SetAsideAllocationDto {
    private Long id;
    private String programmeCode;
    private String programmeName;
    private BigDecimal allocatedAmount;
    private BigDecimal allocationPercentage;
    private String description;

    public SetAsideAllocationDto() {}

    public SetAsideAllocationDto(SetAsideAllocation entity) {
        this.id = entity.getId();
        this.programmeCode = entity.getProgrammeCode();
        this.programmeName = entity.getProgrammeName();
        this.allocatedAmount = entity.getAllocatedAmount();
        this.allocationPercentage = entity.getAllocationPercentage();
        this.description = entity.getDescription();
    }

    // Accessors
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProgrammeCode() { return programmeCode; }
    public String getProgrammeName() { return programmeName; }
    public BigDecimal getAllocatedAmount() { return allocatedAmount; }
    public BigDecimal getAllocationPercentage() { return allocationPercentage; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public void setProgrammeCode(String programmeCode) { this.programmeCode = programmeCode; }
    public void setProgrammeName(String programmeName) { this.programmeName = programmeName; }
    public void setAllocatedAmount(BigDecimal allocatedAmount) { this.allocatedAmount = allocatedAmount; }
    public void setAllocationPercentage(BigDecimal allocationPercentage) { this.allocationPercentage = allocationPercentage; }
}
