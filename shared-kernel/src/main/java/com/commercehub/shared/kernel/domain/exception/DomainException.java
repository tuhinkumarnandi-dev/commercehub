package com.commercehub.shared.kernel.domain.exception;

/**
 * Base class for all domain exceptions.
 *
 * <p>Domain exceptions represent violated business invariants.
 * They are not technical failures — they are the domain saying
 * "this operation is not permitted in the current state."
 *
 * <p><b>When to throw a DomainException vs other exception types:</b>
 * <ul>
 *   <li>{@code DomainException} — a business rule was violated.
 *       e.g. "Cannot ship an order that hasn't been confirmed."</li>
 *   <li>{@code IllegalArgumentException} — a programming error, invalid input
 *       that should have been validated before reaching the domain.</li>
 *   <li>{@code ResourceNotFoundException} (application layer) — an entity
 *       lookup returned no result. Domain doesn't know about "not found."</li>
 * </ul>
 *
 * <p><b>No stack trace capture in production:</b>
 * Domain exceptions represent expected business flows, not unexpected errors.
 * {@code writableStackTrace=false} avoids the expensive stack trace capture
 * for exceptions that will be caught and converted to HTTP 422 responses.
 * For debugging in dev, you can enable stack traces per-exception if needed.
 *
 * <p><b>Subclass naming convention:</b>
 * Name exceptions after the aggregate that throws them and the violated rule.
 * {@code OrderDomainException}, {@code PaymentDomainException},
 * {@code InvalidOrderStateTransitionException}.
 */
public class DomainException extends RuntimeException {

    private final String errorCode;

    public DomainException(String message) {
        super(message, null, true, false); // writableStackTrace=false for perf
        this.errorCode = "DOMAIN_ERROR";
    }

    public DomainException(String message, String errorCode) {
        super(message, null, true, false);
        this.errorCode = errorCode;
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause, true, true); // Keep stack trace when wrapping cause
        this.errorCode = "DOMAIN_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
