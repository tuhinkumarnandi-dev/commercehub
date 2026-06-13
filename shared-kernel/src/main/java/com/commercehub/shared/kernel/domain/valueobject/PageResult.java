package com.commercehub.shared.kernel.domain.valueobject;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Domain pagination result.
 *
 * <p>Wraps a page of results with metadata. Returned from repository
 * methods that return collections. Decoupled from Spring Data's {@code Page}.
 *
 * <p>The {@link #map(Function)} method is essential — it allows the
 * application layer to transform domain objects to DTOs without exposing
 * the underlying Spring Data types.
 *
 * <pre>
 * // Repository returns PageResult of domain objects
 * PageResult&lt;Product&gt; products = productRepository.findAll(pageRequest);
 *
 * // Application layer maps to DTOs cleanly
 * PageResult&lt;ProductDTO&gt; dtos = products.map(ProductMapper::toDTO);
 * </pre>
 *
 * @param <T> type of items in this page
 */
public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) implements ValueObject {

    public PageResult {
        Objects.requireNonNull(content, "Content cannot be null");
        content = Collections.unmodifiableList(content);
        if (page < 0) throw new IllegalArgumentException("Page cannot be negative");
        if (size <= 0) throw new IllegalArgumentException("Size must be positive");
        if (totalElements < 0) throw new IllegalArgumentException(
                "Total elements cannot be negative");
    }

    public static <T> PageResult<T> of(List<T> content, int page, int size,
                                       long totalElements) {
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PageResult<>(content, page, size, totalElements, totalPages);
    }

    public static <T> PageResult<T> empty(int page, int size) {
        return new PageResult<>(List.of(), page, size, 0, 0);
    }

    /**
     * Transforms the content of this page using the given mapper function.
     * All pagination metadata is preserved unchanged.
     */
    public <R> PageResult<R> map(Function<T, R> mapper) {
        Objects.requireNonNull(mapper, "Mapper function cannot be null");
        List<R> mappedContent = content.stream()
                .map(mapper)
                .collect(Collectors.toList());
        return new PageResult<>(mappedContent, page, size, totalElements, totalPages);
    }

    public boolean isEmpty() {
        return content.isEmpty();
    }

    public boolean isFirst() {
        return page == 0;
    }

    public boolean isLast() {
        return page >= totalPages - 1;
    }

    public boolean hasNext() {
        return !isLast();
    }

    public boolean hasPrevious() {
        return !isFirst();
    }
}
