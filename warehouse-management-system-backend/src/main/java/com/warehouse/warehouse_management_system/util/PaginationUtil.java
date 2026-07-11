package com.warehouse.warehouse_management_system.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Utility class that builds pagination metadata and wraps {@link Page} results
 * into a standardised response structure for REST API consumers.
 */
public final class PaginationUtil {

    // Prevent instantiation
    private PaginationUtil() {
        throw new UnsupportedOperationException("PaginationUtil is a utility class.");
    }

    // =========================================================================
    // Inner DTO – PagedResponse
    // =========================================================================

    /**
     * Standardised paginated response envelope.
     *
     * @param <T> type of the page content items
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PagedResponse<T> {

        /** The content of the current page. */
        private List<T> content;

        /** Current page number (0-indexed). */
        private int pageNumber;

        /** Number of items per page. */
        private int pageSize;

        /** Total number of items across all pages. */
        private long totalElements;

        /** Total number of pages. */
        private int totalPages;

        /** {@code true} if this is the last page. */
        private boolean last;

        /** {@code true} if this is the first page. */
        private boolean first;

        /** {@code true} if the current page has no content. */
        private boolean empty;

        /** Number of elements on the current page (may be less than pageSize on the last page). */
        private int numberOfElements;

        /** {@code true} if there is a page before the current one. */
        private boolean hasPrevious;

        /** {@code true} if there is a page after the current one. */
        private boolean hasNext;
    }

    // =========================================================================
    // Inner DTO – PageMetadata
    // =========================================================================

    /**
     * Lightweight pagination metadata without the content payload.
     * Useful when callers only need navigation information.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageMetadata {

        private int pageNumber;
        private int pageSize;
        private long totalElements;
        private int totalPages;
        private boolean first;
        private boolean last;
    }

    // =========================================================================
    // Static Factory Methods
    // =========================================================================

    /**
     * Wraps a Spring Data {@link Page} into a {@link PagedResponse}.
     *
     * @param page Spring Data Page object
     * @param <T>  item type
     * @return populated {@link PagedResponse}
     */
    public static <T> PagedResponse<T> toPagedResponse(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .empty(page.isEmpty())
                .numberOfElements(page.getNumberOfElements())
                .hasPrevious(page.hasPrevious())
                .hasNext(page.hasNext())
                .build();
    }

    /**
     * Wraps a Spring Data {@link Page} into a {@link PagedResponse} with a
     * custom content list (useful after DTO mapping).
     *
     * @param page    original Spring Data {@link Page} (for metadata)
     * @param content the already-mapped list of DTOs
     * @param <T>     item type
     * @return populated {@link PagedResponse}
     */
    public static <T> PagedResponse<T> toPagedResponse(Page<?> page, List<T> content) {
        return PagedResponse.<T>builder()
                .content(content)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .first(page.isFirst())
                .empty(content.isEmpty())
                .numberOfElements(content.size())
                .hasPrevious(page.hasPrevious())
                .hasNext(page.hasNext())
                .build();
    }

    /**
     * Extracts only the {@link PageMetadata} from a Spring Data {@link Page}.
     *
     * @param page Spring Data Page
     * @return pagination metadata
     */
    public static PageMetadata toPageMetadata(Page<?> page) {
        return PageMetadata.builder()
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    /**
     * Validates and normalises a requested page size against allowed bounds.
     *
     * @param requestedSize the page size provided by the caller
     * @return a safe page size clamped between 1 and {@link Constants#MAX_PAGE_SIZE}
     */
    public static int normalizePageSize(int requestedSize) {
        if (requestedSize < 1) {
            return Constants.DEFAULT_PAGE_SIZE;
        }
        return Math.min(requestedSize, Constants.MAX_PAGE_SIZE);
    }

    /**
     * Validates and normalises a requested page number.
     *
     * @param requestedPage the page number provided by the caller (0-indexed)
     * @return a safe page number (minimum 0)
     */
    public static int normalizePageNumber(int requestedPage) {
        return Math.max(requestedPage, 0);
    }

    /**
     * Computes the offset (number of records to skip) for a given page and size.
     *
     * @param pageNumber 0-indexed page number
     * @param pageSize   number of items per page
     * @return the record offset
     */
    public static long calculateOffset(int pageNumber, int pageSize) {
        return (long) pageNumber * pageSize;
    }

    /**
     * Determines whether there are more pages after the current one.
     *
     * @param currentPage 0-indexed current page
     * @param totalPages  total number of pages
     * @return {@code true} if a next page exists
     */
    public static boolean hasNextPage(int currentPage, int totalPages) {
        return currentPage < totalPages - 1;
    }

    /**
     * Determines whether there is a page before the current one.
     *
     * @param currentPage 0-indexed current page
     * @return {@code true} if a previous page exists
     */
    public static boolean hasPreviousPage(int currentPage) {
        return currentPage > 0;
    }
}
