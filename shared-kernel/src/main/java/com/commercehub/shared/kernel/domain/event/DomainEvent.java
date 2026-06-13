package com.commercehub.shared.kernel.domain.event;

import lombok.Getter;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Base class for all Domain Events.
 *
 * <p>A Domain Event represents something that happened in the domain that
 * domain experts care about. It is a fact — it happened in the past and
 * is immutable. The name is always in past tense: {@code OrderPlaced},
 * {@code PaymentCompleted}, {@code UserRegistered}.
 *
 * <p><b>Event Identity:</b>
 * Each event has a unique {@code eventId}. This enables:
 * <ul>
 *   <li>Idempotent event consumers (check if already processed by eventId)</li>
 *   <li>Distributed tracing correlation</li>
 *   <li>Event deduplication in message brokers</li>
 * </ul>
 *
 * <p><b>Event Type String:</b>
 * The {@code eventType} is a stable string identifier for the event class.
 * Use it for routing, logging, and schema registries. Convention:
 * {@code AGGREGATE_NAME.EVENT_NAME} e.g. {@code "ORDER.ORDER_PLACED"}.
 * Never use the class name directly — it breaks if you refactor.
 *
 * <p><b>occurredAt:</b>
 * The instant the event was created in memory (not persisted). For
 * event sourcing or audit trails, treat this as the business timestamp.
 *
 * <p><b>Aggregate correlation:</b>
 * Every event carries the {@code aggregateId} of the root that raised it.
 * This is the foreign key that lets consumers correlate events back to
 * the source aggregate without loading it.
 */
@Getter
public abstract class DomainEvent {

    private final UUID eventId;
    private final UUID aggregateId;
    private final String eventType;
    private final Instant occurredAt;

    protected DomainEvent(UUID aggregateId, String eventType) {
        this.eventId = UUID.randomUUID();
        this.aggregateId = Objects.requireNonNull(aggregateId,
                "Aggregate ID cannot be null in domain event");
        this.eventType = Objects.requireNonNull(eventType,
                "Event type cannot be null");
        if (eventType.isBlank()) {
            throw new IllegalArgumentException("Event type cannot be blank");
        }
        this.occurredAt = Instant.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DomainEvent that = (DomainEvent) o;
        return Objects.equals(eventId, that.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    @Override
    public String toString() {
        return "%s{eventId=%s, aggregateId=%s, occurredAt=%s}"
                .formatted(getClass().getSimpleName(), eventId, aggregateId, occurredAt);
    }
}
