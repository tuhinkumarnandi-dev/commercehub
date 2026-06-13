package com.commercehub.shared.kernel.util;

import com.commercehub.shared.kernel.domain.exception.DomainException;

import java.util.Collection;

/**
 * Guard clauses for domain invariant enforcement.
 *
 * <p>Replaces verbose null/blank/range checks with intention-revealing
 * one-liners at aggregate boundaries. Every public domain method that
 * takes parameters should guard its inputs.
 *
 * <p><b>Why not use Objects.requireNonNull?</b>
 * {@code Objects.requireNonNull} throws {@code NullPointerException} —
 * a programming error signal. {@code Guard.notNull} throws
 * {@code DomainException} — a business rule violation signal.
 * They communicate different things to the caller.
 *
 * <p><b>Usage:</b>
 * <pre>
 * public void assignRole(Role role) {
 *     Guard.notNull(role, "Role cannot be null", "INVALID_ROLE");
 *     this.roles.add(role);
 * }
 *
 * public static Money of(BigDecimal amount, Currency currency) {
 *     Guard.notNull(amount, "Amount is required", "INVALID_MONEY");
 *     Guard.notNegative(amount, "Amount cannot be negative", "INVALID_MONEY");
 *     return new Money(amount, currency);
 * }
 * </pre>
 *
 * <p>This is a utility class — no instantiation.
 */
public final class Guard {

    private Guard() {
        throw new UnsupportedOperationException("Guard is a utility class");
    }

    // ── Null Checks ──────────────────────────────────────────────────────────

    public static <T> T notNull(T value, String message) {
        if (value == null) {
            throw new DomainException(message, "GUARD_NULL");
        }
        return value;
    }

    public static <T> T notNull(T value, String message, String errorCode) {
        if (value == null) {
            throw new DomainException(message, errorCode);
        }
        return value;
    }

    // ── String Checks ────────────────────────────────────────────────────────

    public static String notBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message, "GUARD_BLANK");
        }
        return value.strip();
    }

    public static String notBlank(String value, String message, String errorCode) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message, errorCode);
        }
        return value.strip();
    }

    public static String maxLength(String value, int max, String message) {
        notNull(value, message);
        if (value.length() > max) {
            throw new DomainException(message, "GUARD_MAX_LENGTH");
        }
        return value;
    }

    public static String minLength(String value, int min, String message) {
        notNull(value, message);
        if (value.length() < min) {
            throw new DomainException(message, "GUARD_MIN_LENGTH");
        }
        return value;
    }

    public static String lengthBetween(String value, int min, int max, String message) {
        notNull(value, message);
        if (value.length() < min || value.length() > max) {
            throw new DomainException(message, "GUARD_LENGTH_RANGE");
        }
        return value;
    }

    // ── Numeric Checks ───────────────────────────────────────────────────────

    public static int positive(int value, String message) {
        if (value <= 0) {
            throw new DomainException(message, "GUARD_NOT_POSITIVE");
        }
        return value;
    }

    public static int nonNegative(int value, String message) {
        if (value < 0) {
            throw new DomainException(message, "GUARD_NEGATIVE");
        }
        return value;
    }

    public static int range(int value, int min, int max, String message) {
        if (value < min || value > max) {
            throw new DomainException(message, "GUARD_OUT_OF_RANGE");
        }
        return value;
    }

    public static java.math.BigDecimal notNegative(java.math.BigDecimal value, String message) {
        notNull(value, message);
        if (value.compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new DomainException(message, "GUARD_NEGATIVE");
        }
        return value;
    }

    public static java.math.BigDecimal positive(java.math.BigDecimal value, String message) {
        notNull(value, message);
        if (value.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new DomainException(message, "GUARD_NOT_POSITIVE");
        }
        return value;
    }

    // ── Collection Checks ────────────────────────────────────────────────────

    public static <T extends Collection<?>> T notEmpty(T collection, String message) {
        notNull(collection, message);
        if (collection.isEmpty()) {
            throw new DomainException(message, "GUARD_EMPTY_COLLECTION");
        }
        return collection;
    }

    public static <T extends Collection<?>> T maxSize(T collection, int max, String message) {
        notNull(collection, message);
        if (collection.size() > max) {
            throw new DomainException(message, "GUARD_MAX_SIZE");
        }
        return collection;
    }

    // ── State Checks ─────────────────────────────────────────────────────────

    /**
     * Asserts a condition is true; throws DomainException if false.
     * Use for state invariants that can't be expressed as null/range checks.
     *
     * <pre>
     * Guard.isTrue(order.getStatus() == PENDING,
     *     "Can only confirm a PENDING order", "INVALID_ORDER_STATE");
     * </pre>
     */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new DomainException(message, "GUARD_CONDITION_FALSE");
        }
    }

    public static void isTrue(boolean condition, String message, String errorCode) {
        if (!condition) {
            throw new DomainException(message, errorCode);
        }
    }

    /**
     * Asserts a condition is false; throws DomainException if true.
     */
    public static void isFalse(boolean condition, String message) {
        if (condition) {
            throw new DomainException(message, "GUARD_CONDITION_TRUE");
        }
    }

    public static void isFalse(boolean condition, String message, String errorCode) {
        if (condition) {
            throw new DomainException(message, errorCode);
        }
    }
}
