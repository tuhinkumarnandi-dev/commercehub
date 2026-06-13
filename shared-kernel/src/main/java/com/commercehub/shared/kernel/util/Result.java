package com.commercehub.shared.kernel.util;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Result type for operations that can succeed or fail with a known error.
 *
 * <p>An alternative to throwing exceptions for expected failure cases in
 * the application layer. Use when:
 * <ul>
 *   <li>The failure is an expected business outcome (not a bug)</li>
 *   <li>The caller needs to handle both success and failure explicitly</li>
 *   <li>You want to compose operations without try/catch chains</li>
 * </ul>
 *
 * <p>Do NOT use for:
 * <ul>
 *   <li>Programming errors (NPE, ClassCast) — let them propagate</li>
 *   <li>Infrastructure failures (DB down) — throw exceptions</li>
 * </ul>
 *
 * <p><b>Example usage:</b>
 * <pre>
 * Result&lt;Order, OrderError&gt; result = orderService.placeOrder(command);
 *
 * result
 *     .onSuccess(order -> log.info("Order placed: {}", order.getId()))
 *     .onFailure(error -> log.warn("Order failed: {}", error.message()));
 *
 * // Or map to a different type
 * ApiResponse response = result
 *     .map(OrderResponse::from)
 *     .fold(
 *         ApiResponse::success,
 *         error -> ApiResponse.error(error.code(), error.message())
 *     );
 * </pre>
 *
 * @param <S> success type
 * @param <F> failure type
 */
public sealed interface Result<S, F> permits Result.Success, Result.Failure {

    static <S, F> Result<S, F> success(S value) {
        return new Success<>(value);
    }

    static <S, F> Result<S, F> failure(F error) {
        return new Failure<>(error);
    }

    boolean isSuccess();

    boolean isFailure();

    Optional<S> getValue();

    Optional<F> getError();

    /**
     * Transforms the success value, leaving failure unchanged.
     */
    <R> Result<R, F> map(Function<S, R> mapper);

    /**
     * Chains two Result-returning operations (flatMap / bind).
     */
    <R> Result<R, F> flatMap(Function<S, Result<R, F>> mapper);

    /**
     * Transforms the failure value, leaving success unchanged.
     */
    <G> Result<S, G> mapFailure(Function<F, G> mapper);

    /**
     * Collapses both paths to a single value.
     */
    <R> R fold(Function<S, R> onSuccess, Function<F, R> onFailure);

    /**
     * Executes a side effect on success, returns this for chaining.
     */
    Result<S, F> onSuccess(Consumer<S> action);

    /**
     * Executes a side effect on failure, returns this for chaining.
     */
    Result<S, F> onFailure(Consumer<F> action);

    /**
     * Returns the success value or throws if this is a failure.
     *
     * @throws IllegalStateException if this is a Failure
     */
    S getOrThrow();

    // ── Implementations ──────────────────────────────────────────────────────

    record Success<S, F>(S value) implements Result<S, F> {

        public Success {
            Objects.requireNonNull(value, "Success value cannot be null");
        }

        @Override public boolean isSuccess() { return true; }
        @Override public boolean isFailure() { return false; }
        @Override public Optional<S> getValue() { return Optional.of(value); }
        @Override public Optional<F> getError() { return Optional.empty(); }

        @Override
        public <R> Result<R, F> map(Function<S, R> mapper) {
            Objects.requireNonNull(mapper);
            return new Success<>(mapper.apply(value));
        }

        @Override
        public <R> Result<R, F> flatMap(Function<S, Result<R, F>> mapper) {
            Objects.requireNonNull(mapper);
            return mapper.apply(value);
        }

        @Override
        public <G> Result<S, G> mapFailure(Function<F, G> mapper) {
            return new Success<>(value); // Success is unaffected by mapFailure
        }

        @Override
        public <R> R fold(Function<S, R> onSuccess, Function<F, R> onFailure) {
            Objects.requireNonNull(onSuccess);
            return onSuccess.apply(value);
        }

        @Override
        public Result<S, F> onSuccess(Consumer<S> action) {
            Objects.requireNonNull(action);
            action.accept(value);
            return this;
        }

        @Override
        public Result<S, F> onFailure(Consumer<F> action) {
            return this; // No-op
        }

        @Override
        public S getOrThrow() {
            return value;
        }
    }

    record Failure<S, F>(F error) implements Result<S, F> {

        public Failure {
            Objects.requireNonNull(error, "Failure error cannot be null");
        }

        @Override public boolean isSuccess() { return false; }
        @Override public boolean isFailure() { return true; }
        @Override public Optional<S> getValue() { return Optional.empty(); }
        @Override public Optional<F> getError() { return Optional.of(error); }

        @Override
        @SuppressWarnings("unchecked")
        public <R> Result<R, F> map(Function<S, R> mapper) {
            return (Result<R, F>) this; // Cast is safe — F is unchanged
        }

        @Override
        @SuppressWarnings("unchecked")
        public <R> Result<R, F> flatMap(Function<S, Result<R, F>> mapper) {
            return (Result<R, F>) this;
        }

        @Override
        public <G> Result<S, G> mapFailure(Function<F, G> mapper) {
            Objects.requireNonNull(mapper);
            return new Failure<>(mapper.apply(error));
        }

        @Override
        public <R> R fold(Function<S, R> onSuccess, Function<F, R> onFailure) {
            Objects.requireNonNull(onFailure);
            return onFailure.apply(error);
        }

        @Override
        public Result<S, F> onSuccess(Consumer<S> action) {
            return this; // No-op
        }

        @Override
        public Result<S, F> onFailure(Consumer<F> action) {
            Objects.requireNonNull(action);
            action.accept(error);
            return this;
        }

        @Override
        public S getOrThrow() {
            throw new IllegalStateException(
                    "Cannot get value from a Failure result: " + error);
        }
    }
}
