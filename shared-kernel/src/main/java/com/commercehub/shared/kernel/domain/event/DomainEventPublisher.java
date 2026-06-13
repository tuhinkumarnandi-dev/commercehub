package com.commercehub.shared.kernel.domain.event;

import com.commercehub.shared.kernel.domain.AggregateRoot;

/**
 * Port for publishing domain events.
 *
 * <p>This interface belongs to the domain layer but is implemented
 * in the infrastructure layer (Spring Application Events, Kafka, etc).
 * Application layer use cases depend on this interface, never the implementation.
 *
 * <p><b>Usage pattern in application layer:</b>
 * <pre>
 * {@code
 * @Transactional
 * public OrderResult placeOrder(PlaceOrderCommand command) {
 *     var order = Order.place(...);
 *     var savedOrder = orderRepository.save(order);
 *
 *     // Dispatch events AFTER successful commit
 *     eventPublisher.publishAll(savedOrder);
 *
 *     return OrderResult.from(savedOrder);
 * }
 * }
 * </pre>
 *
 * <p><b>Transaction boundary:</b>
 * In the Spring implementation, events published via {@code ApplicationEventPublisher}
 * with {@code @TransactionalEventListener(phase = AFTER_COMMIT)} guarantee that
 * events are only processed after the database transaction commits successfully.
 * This prevents ghost events for rolled-back transactions.
 */
public interface DomainEventPublisher {

    /**
     * Publishes a single domain event.
     */
    void publish(DomainEvent event);

    /**
     * Publishes all accumulated domain events from an aggregate root,
     * then clears the event list. This is the standard call pattern.
     *
     * @param aggregateRoot the aggregate whose events to publish and clear
     */
    default void publishAll(AggregateRoot aggregateRoot) {
        aggregateRoot.getDomainEvents().forEach(this::publish);
        aggregateRoot.clearDomainEvents();
    }
}
