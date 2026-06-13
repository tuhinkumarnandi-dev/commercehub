package com.commercehub.shared.kernel.domain.valueobject;

import com.commercehub.shared.kernel.domain.exception.DomainException;

/**
 * Domain-level pagination request.
 *
 * <p>Decouples domain/application layer pagination from Spring Data's
 * {@code Pageable}. The infrastructure layer converts this to {@code Pageable}
 * when constructing JPA queries.
 *
 * <p>Zero-based page index. Page 0 = first page.
 * Maximum page size is capped at 100 to prevent abusive queries.
 */
public record PageRequest(int page, int size, String sortBy, SortDirection direction)
        implements ValueObject {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public enum SortDirection {
        ASC, DESC
    }

    public PageRequest {
        if (page < 0) {
            throw new DomainException("Page index cannot be negative: " + page,
                    "INVALID_PAGE_REQUEST");
        }
        if (size <= 0 || size > MAX_SIZE) {
            throw new DomainException(
                    "Page size must be between 1 and %d, got: %d".formatted(MAX_SIZE, size),
                    "INVALID_PAGE_REQUEST"
            );
        }
        if (direction == null) direction = SortDirection.DESC;
    }

    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size, "createdAt", SortDirection.DESC);
    }

    public static PageRequest of(int page, int size, String sortBy) {
        return new PageRequest(page, size, sortBy, SortDirection.DESC);
    }

    public static PageRequest firstPage() {
        return new PageRequest(0, DEFAULT_SIZE, "createdAt", SortDirection.DESC);
    }

    /** Returns the offset for SQL LIMIT/OFFSET queries. */
    public int offset() {
        return page * size;
    }
}
