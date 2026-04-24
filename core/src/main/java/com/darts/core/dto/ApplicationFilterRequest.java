package com.darts.core.dto;

import com.darts.core.domain.SetAsideApplication;

/**
 * Encapsulates all dynamic filtering, sorting, and pagination parameters
 * for querying {@link SetAsideApplication} entities.
 *
 * <p>All filter fields are optional; a {@code null} value means "no filter"
 * on that attribute.  The service layer delegates construction of the
 * underlying JPA {@code Specification} to
 * {@code SetAsideApplicationSpecification}.
 */
public class ApplicationFilterRequest {

    // -----------------------------------------------------------------------
    // Filter fields
    // -----------------------------------------------------------------------

    /** Filter by member identifier (exact match). */
    private String memberId;

    /** Filter by institution name (case-insensitive LIKE). */
    private String institutionName;

    /** Filter by lifecycle status. */
    private SetAsideApplication.Status status;

    /** Filter by fiscal year (exact match). */
    private Integer fiscalYear;

    /** Filter applications with totalAmount greater than or equal to this value. */
    private java.math.BigDecimal totalAmountMin;

    /** Filter applications with totalAmount less than or equal to this value. */
    private java.math.BigDecimal totalAmountMax;

    /** Filter applications submitted on or after this date (inclusive). */
    private java.time.LocalDate submissionDateFrom;

    /** Filter applications submitted on or before this date (inclusive). */
    private java.time.LocalDate submissionDateTo;

    // -----------------------------------------------------------------------
    // Sorting
    // -----------------------------------------------------------------------

    /**
     * Field name by which results should be sorted.
     * Allowed values: {@code id}, {@code memberId}, {@code institutionName},
     * {@code totalAmount}, {@code fiscalYear}, {@code status},
     * {@code submissionDate}, {@code createdAt}.
     * Defaults to {@code createdAt}.
     */
    private String sortBy = "createdAt";

    /**
     * Sort direction. Allowed values: {@code ASC}, {@code DESC}.
     * Defaults to {@code DESC}.
     */
    private String sortDirection = "DESC";

    // -----------------------------------------------------------------------
    // Pagination
    // -----------------------------------------------------------------------

    /** Zero-based page number. Defaults to 0. */
    private int page = 0;

    /** Number of records per page. Defaults to 20, maximum 200. */
    private int size = 20;

    // -----------------------------------------------------------------------
    // No-arg constructor
    // -----------------------------------------------------------------------

    public ApplicationFilterRequest() {
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getInstitutionName() {
        return institutionName;
    }

    public void setInstitutionName(String institutionName) {
        this.institutionName = institutionName;
    }

    public SetAsideApplication.Status getStatus() {
        return status;
    }

    public void setStatus(SetAsideApplication.Status status) {
        this.status = status;
    }

    public Integer getFiscalYear() {
        return fiscalYear;
    }

    public void setFiscalYear(Integer fiscalYear) {
        this.fiscalYear = fiscalYear;
    }

    public java.math.BigDecimal getTotalAmountMin() {
        return totalAmountMin;
    }

    public void setTotalAmountMin(java.math.BigDecimal totalAmountMin) {
        this.totalAmountMin = totalAmountMin;
    }

    public java.math.BigDecimal getTotalAmountMax() {
        return totalAmountMax;
    }

    public void setTotalAmountMax(java.math.BigDecimal totalAmountMax) {
        this.totalAmountMax = totalAmountMax;
    }

    public java.time.LocalDate getSubmissionDateFrom() {
        return submissionDateFrom;
    }

    public void setSubmissionDateFrom(java.time.LocalDate submissionDateFrom) {
        this.submissionDateFrom = submissionDateFrom;
    }

    public java.time.LocalDate getSubmissionDateTo() {
        return submissionDateTo;
    }

    public void setSubmissionDateTo(java.time.LocalDate submissionDateTo) {
        this.submissionDateTo = submissionDateTo;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
