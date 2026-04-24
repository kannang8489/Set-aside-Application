package com.darts.core.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "set_aside_allocations")
public class SetAsideAllocation extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "set_aside_alloc_seq")
    @SequenceGenerator(name = "set_aside_alloc_seq",
                       sequenceName = "set_aside_allocations_id_seq",
                       allocationSize = 50)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private SetAsideApplication application;

    @Column(name = "programme_code", nullable = false, length = 50)
    private String programmeCode;

    @Column(name = "programme_name", nullable = false, length = 255)
    private String programmeName;

    @Column(name = "allocated_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal allocatedAmount;

    @Column(name = "allocation_percentage", nullable = false, precision = 7, scale = 4)
    private BigDecimal allocationPercentage;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    protected SetAsideAllocation() {
    }

    public SetAsideAllocation(String programmeCode, String programmeName,
                              BigDecimal allocatedAmount, BigDecimal allocationPercentage) {
        this.programmeCode = programmeCode;
        this.programmeName = programmeName;
        this.allocatedAmount = allocatedAmount;
        this.allocationPercentage = allocationPercentage;
    }

    public Long getId() { return id; }
    public SetAsideApplication getApplication() { return application; }
    public void setApplication(SetAsideApplication application) { this.application = application; }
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
