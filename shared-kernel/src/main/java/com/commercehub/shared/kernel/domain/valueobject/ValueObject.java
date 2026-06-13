package com.commercehub.shared.kernel.domain.valueobject;

/**
 * Marker interface for Value Objects.
 *
 * <p>Value Objects are defined by their attributes, not by an identity.
 * Two Money instances with the same amount and currency are always equal.
 * Two User entities with the same name are NOT equal unless they share an ID.
 *
 * <p><b>Rules all Value Objects must follow:</b>
 * <ol>
 *   <li><b>Immutability</b> — all fields are final, no setters. Use Java records
 *       where possible; they enforce this at the language level.</li>
 *   <li><b>Structural equality</b> — equals() and hashCode() compare all fields.</li>
 *   <li><b>Self-validation</b> — invariants are enforced in the constructor.
 *       An instance that exists is always valid. No invalid Money, no invalid Email.</li>
 *   <li><b>No identity</b> — no UUID field, no database ID.</li>
 *   <li><b>Side-effect free</b> — methods return new instances, never mutate state.</li>
 * </ol>
 *
 * <p>Prefer Java {@code record} types for Value Objects. Records automatically
 * provide immutability, equals, hashCode, and toString. Only use a class when
 * you need inheritance or complex constructor logic that records cannot express.
 *
 * <pre>
 * // Preferred — record enforces immutability at language level
 * public record Email(String value) implements ValueObject {
 *     public Email {
 *         Objects.requireNonNull(value);
 *         // validation...
 *     }
 * }
 *
 * // Alternative — class when record won't work
 * public final class Money implements ValueObject {
 *     private final BigDecimal amount;
 *     private final Currency currency;
 *     // ...
 * }
 * </pre>
 */
public interface ValueObject {
    // Marker interface — no methods required.
    // Presence signals intent to readers and enables type-based tooling.
}
