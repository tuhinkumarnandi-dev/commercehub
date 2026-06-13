package com.commercehub.shared.kernel.domain.valueobject;

import com.commercehub.shared.kernel.domain.exception.DomainException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Money Value Object — the canonical representation of monetary amounts.
 *
 * <p><b>Why not BigDecimal?</b>
 * Raw BigDecimal has no currency context. {@code 100.00} could be INR or USD —
 * completely different values. Money bundles amount + currency together and
 * enforces that arithmetic only happens between same-currency amounts.
 *
 * <p><b>Why not double/float?</b>
 * Floating point arithmetic is binary — it cannot represent 0.10 exactly.
 * {@code 0.1 + 0.2 = 0.30000000000000004} in IEEE 754. This is catastrophic
 * for financial calculations. Always use BigDecimal for money.
 *
 * <p><b>Scale normalization:</b>
 * All amounts are normalized to the currency's default fraction digits:
 * INR/USD = 2 decimal places, JPY = 0 decimal places.
 * This prevents equality bugs where {@code 100.0} ≠ {@code 100.00}.
 *
 * <p><b>Immutability:</b>
 * All arithmetic returns new Money instances. Existing instances are never mutated.
 * This is safe for use in multi-threaded environments without synchronization.
 *
 * <p><b>Negative amounts:</b>
 * Money is always non-negative. Use separate semantics for debits/credits
 * (e.g. a {@code Refund} domain object) rather than negative Money.
 *
 * <p>This class is intentionally NOT a Java record because it requires
 * normalization logic in the canonical constructor that records express awkwardly,
 * and because we want to hide the internal BigDecimal from careless direct access.
 */
public final class Money implements ValueObject {

    // Canonical currency constants for this platform
    public static final Currency INR = Currency.getInstance("INR");
    public static final Currency USD = Currency.getInstance("USD");
    public static final Currency EUR = Currency.getInstance("EUR");

    private final BigDecimal amount;
    private final Currency currency;

    private Money(BigDecimal amount, Currency currency) {
        Objects.requireNonNull(amount, "Money amount cannot be null");
        Objects.requireNonNull(currency, "Money currency cannot be null");

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(
                    "Money amount cannot be negative: %s".formatted(amount),
                    "INVALID_MONEY_AMOUNT"
            );
        }

        // Normalize scale — critical for consistent equality behaviour
        this.amount = amount.setScale(
                currency.getDefaultFractionDigits(),
                RoundingMode.HALF_UP
        );
        this.currency = currency;
    }

    // ── Factory Methods ──────────────────────────────────────────────────────

    public static Money of(BigDecimal amount, Currency currency) {
        return new Money(amount, currency);
    }

    public static Money of(String amount, Currency currency) {
        return new Money(new BigDecimal(amount), currency);
    }

    public static Money ofINR(BigDecimal amount) {
        return new Money(amount, INR);
    }

    public static Money ofINR(String amount) {
        return new Money(new BigDecimal(amount), INR);
    }

    public static Money ofUSD(BigDecimal amount) {
        return new Money(amount, USD);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public static Money zeroINR() {
        return zero(INR);
    }

    // ── Arithmetic ───────────────────────────────────────────────────────────

    /**
     * Adds two Money amounts. Both must be the same currency.
     *
     * @throws DomainException if currencies differ
     */
    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    /**
     * Subtracts the given amount. Result must not be negative.
     *
     * @throws DomainException if currencies differ or result would be negative
     */
    public Money subtract(Money other) {
        assertSameCurrency(other);
        BigDecimal result = this.amount.subtract(other.amount);
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(
                    "Subtraction would result in negative money: %s - %s"
                            .formatted(this, other),
                    "NEGATIVE_MONEY_RESULT"
            );
        }
        return new Money(result, this.currency);
    }

    /**
     * Multiplies by a non-negative integer. Used for quantity × unit price.
     */
    public Money multiply(int multiplier) {
        if (multiplier < 0) {
            throw new DomainException(
                    "Multiplier cannot be negative: " + multiplier,
                    "INVALID_MULTIPLIER"
            );
        }
        return new Money(this.amount.multiply(BigDecimal.valueOf(multiplier)), this.currency);
    }

    /**
     * Multiplies by a BigDecimal factor. Used for percentage discounts, tax rates etc.
     * Example: {@code price.multiply(new BigDecimal("0.18"))} for 18% GST.
     */
    public Money multiply(BigDecimal factor) {
        if (factor.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(
                    "Multiplication factor cannot be negative: " + factor,
                    "INVALID_FACTOR"
            );
        }
        return new Money(this.amount.multiply(factor), this.currency);
    }

    /**
     * Calculates percentage of this amount.
     * Example: {@code price.percentage(new BigDecimal("18"))} for 18% GST amount.
     */
    public Money percentage(BigDecimal percent) {
        return multiply(percent.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));
    }

    // ── Comparison ───────────────────────────────────────────────────────────

    public boolean isGreaterThan(Money other) {
        assertSameCurrency(other);
        return this.amount.compareTo(other.amount) > 0;
    }

    public boolean isGreaterThanOrEqualTo(Money other) {
        assertSameCurrency(other);
        return this.amount.compareTo(other.amount) >= 0;
    }

    public boolean isLessThan(Money other) {
        assertSameCurrency(other);
        return this.amount.compareTo(other.amount) < 0;
    }

    public boolean isLessThanOrEqualTo(Money other) {
        assertSameCurrency(other);
        return this.amount.compareTo(other.amount) <= 0;
    }

    public boolean isZero() {
        return this.amount.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isPositive() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }

    // ── Currency Conversion ──────────────────────────────────────────────────

    /**
     * Returns the amount in the smallest currency unit (paise for INR, cents for USD).
     * Payment gateways (Razorpay, Stripe) require amounts in smallest unit.
     *
     * <pre>
     * Money.ofINR("100.50").toSmallestUnit() // returns 10050 (paise)
     * Money.ofUSD("10.99").toSmallestUnit()  // returns 1099 (cents)
     * </pre>
     */
    public long toSmallestUnit() {
        int fractionDigits = currency.getDefaultFractionDigits();
        if (fractionDigits == 0) {
            return amount.longValueExact();
        }
        BigDecimal multiplier = BigDecimal.TEN.pow(fractionDigits);
        return amount.multiply(multiplier).longValueExact();
    }

    // ── Accessors ────────────────────────────────────────────────────────────

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public String getCurrencyCode() {
        return currency.getCurrencyCode();
    }

    // ── Validation ───────────────────────────────────────────────────────────

    private void assertSameCurrency(Money other) {
        Objects.requireNonNull(other, "Other money cannot be null");
        if (!this.currency.equals(other.currency)) {
            throw new DomainException(
                    "Cannot perform arithmetic on different currencies: %s and %s"
                            .formatted(this.currency.getCurrencyCode(), other.currency.getCurrencyCode()),
                    "CURRENCY_MISMATCH"
            );
        }
    }

    // ── Object ───────────────────────────────────────────────────────────────

    /**
     * Structural equality — two Money instances are equal if amount and currency match.
     * Uses BigDecimal.compareTo() to handle scale differences correctly:
     * {@code 100.00 == 100.0} (same value, different scale).
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        // compareTo instead of equals — BigDecimal.equals("100.00", "100.0") = false!
        return this.amount.compareTo(money.amount) == 0
                && Objects.equals(this.currency, money.currency);
    }

    @Override
    public int hashCode() {
        // Normalize before hashing — strip trailing zeros so 100.00 and 100.0 hash equally
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    /**
     * Human-readable format. Use this for logging only —
     * for serialization use getAmount() and getCurrencyCode() separately.
     */
    @Override
    public String toString() {
        return "%s %s".formatted(currency.getCurrencyCode(), amount.toPlainString());
    }
}
