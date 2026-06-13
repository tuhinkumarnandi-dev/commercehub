package com.commercehub.shared.kernel.domain;

import com.commercehub.shared.kernel.domain.event.DomainEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Base class for all Aggregate Roots.
 *
 * <p>An Aggregate Root is the sole entry point into an aggregate cluster.
 * External objects may only hold references to the root, never to internal
 * entities. All invariants of the aggregate are enforced through the root.
 *
 * <p><b>Domain Event Collection Pattern:</b>
 * Events are registered during domain operations and held here in memory.
 * The application layer (use case) dispatches them AFTER a successful
 * transaction commit. This guarantees events are only published for
 * persisted state changes.
 *
 * <pre>
 * // Application layer pattern (correct):
 * var order = orderRepository.save(order);          // 1. Persist first
 * order.getDomainEvents().forEach(publisher::publish); // 2. Then publish
 * order.clearDomainEvents();                         // 3. Then clear
 *
 * // Never publish before persisting — partial failures leave ghost events
 * </pre>
 *
 * <p><b>Why transient?</b>
 * The events list is marked transient so JPA/serialization frameworks
 * do not attempt to persist it. Events are ephemeral — they exist only
 * for the duration of a use case execution.
 */
public abstract class AggregateRoot extends Entity {

    private transient final List<DomainEvent> domainEvents = new ArrayList<>();

    protected AggregateRoot() {
        super();
    }

    protected AggregateRoot(UUID id) {
        super(id);
    }

    /**
     * Registers a domain event to be dispatched after the current transaction
     * commits. Call this from domain methods when a meaningful state change occurs.
     *
     * @param event the domain event to register; must not be null
     */
    protected void registerEvent(DomainEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Domain event cannot be null");
        }
        this.domainEvents.add(event);
    }

    /**
     * Returns an unmodifiable snapshot of accumulated domain events.
     * The application layer uses this to dispatch events post-commit.
     */
    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    /**
     * Clears all accumulated domain events after they have been dispatched.
     * Must be called by the application layer after successful event publishing.
     */
    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    /**
     * Convenience method to check if any events are pending dispatch.
     */
    public boolean hasDomainEvents() {
        return !domainEvents.isEmpty();
    }
}
