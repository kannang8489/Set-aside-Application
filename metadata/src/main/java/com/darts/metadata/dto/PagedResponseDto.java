package com.darts.metadata.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generic paginated response DTO.
 *
 * <p>Wraps a page of results together with pagination metadata so clients
 * can implement consistent pagination controls without parsing link headers.
 *
 * <p>Example JSON:
 * <pre>{@code
 * {
 *   "success": true,
 *   "message": "OK",
 *   "data": [...],
 *   "page": 0,
 *   "size": 20,
 *   "totalElements": 57,
 *   "totalPages": 3,
 *   "first": true,
 *   "last": false
 * }
 * }</pre>
 *
 * <p><strong>No intra-project dependencies</strong> — part of the metadata
 * foundation layer.
 *
 * @param <T> the element type of the page content
 */
public class PagedResponseDto<T> {

    private boolean success;
    private String message;
    private List<T> data;

    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /** No-arg constructor required for serialisation frameworks. */
    public PagedResponseDto() {
    }

    /**
     * Fully parameterised constructor.
     *
     * @param data          page content
     * @param page          current page number (0-based)
     * @param size          page size requested
     * @param totalElements total number of matching elements across all pages
     */
    public PagedResponseDto(List<T> data, int page, int size, long totalElements) {
        this.success = true;
        this.message = "OK";
        this.data = data != null
                ? Collections.unmodifiableList(new ArrayList<>(data))
                : Collections.emptyList();
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        this.first = (page == 0);
        this.last = (page >= this.totalPages - 1);
    }

    // -----------------------------------------------------------------------
    // Static factory
    // -----------------------------------------------------------------------

    /**
     * Creates a {@code PagedResponseDto} from a page of data.
     *
     * @param data          content for the current page
     * @param page          current page number (0-based)
     * @param size          page size
     * @param totalElements grand total of matching records
     * @param <T>           element type
     * @return a fully populated {@code PagedResponseDto}
     */
    public static <T> PagedResponseDto<T> of(List<T> data, int page, int size, long totalElements) {
        return new PagedResponseDto<>(data, page, size, totalElements);
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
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

    public long getTotalElements() {
        return totalElements;
    }

    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public void setFirst(boolean first) {
        this.first = first;
    }

    public boolean isLast() {
        return last;
    }

    public void setLast(boolean last) {
        this.last = last;
    }
}
