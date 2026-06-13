package com.commercehub.shared.kernel.domain.valueobject;

import com.commercehub.shared.kernel.domain.exception.DomainException;

import java.util.Objects;

/**
 * Quantity Value Object.
 *
 * <p>Wraps an integer quantity with domain-level validation.
 * Prevents the primitive obsession anti-pattern where raw {@code int}
 * values leak through aggregate boundaries without validation.
 *
 * <p>Why not just use {@code int}? Because {@code int quantity = -5}
 * compiles fine. {@code new Quantity(-5)} throws immediately at the boundary.
 *
 * <p>Quantity is always positive (> 0). A quantity of zero means the item
 * should be removed — represent that with explicit domain operations,
 * not a zero-quantity.
 */
public record Quantity(int value) implements ValueObject {

    public static final Quantity ONE = new Quantity(1);

    public Quantity {
        if (value <= 0) {
            throw new DomainException(
                    "Quantity must be positive, got: " + value,
                    "INVALID_QUANTITY"
            );
        }
    }

    public static Quantity of(int value) {
        return new Quantity(value);
    }

    public Quantity add(Quantity other) {
        Objects.requireNonNull(other, "Other quantity cannot be null");
        return new Quantity(this.value + other.value);
    }

    public Quantity subtract(Quantity other) {
        Objects.requireNonNull(other, "Other quantity cannot be null");
        int result = this.value - other.value;
        if (result <= 0) {
            throw new DomainException(
                    "Quantity subtraction would result in non-positive value: %d - %d = %d"
                            .formatted(this.value, other.value, result),
                    "INVALID_QUANTITY_OPERATION"
            );
        }
        return new Quantity(result);
    }

    public boolean isGreaterThan(Quantity other) {
        Objects.requireNonNull(other);
        return this.value > other.value;
    }

    public boolean isGreaterThanOrEqualTo(Quantity other) {
        Objects.requireNonNull(other);
        return this.value >= other.value;
    }

    /**
     * Calculates total money: quantity × unit price.
     */
    public Money totalFor(Money unitPrice) {
        Objects.requireNonNull(unitPrice, "Unit price cannot be null");
        return unitPrice.multiply(this.value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
