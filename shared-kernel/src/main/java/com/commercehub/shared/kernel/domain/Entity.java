package com.commercehub.shared.kernel.domain;

import lombok.Getter;

import java.util.Objects;
import java.util.UUID;

/**
 * Base class for all Domain Entities.
 *
 * <p>Entity identity is defined by its ID, not its attributes.
 * Two User objects with the same email but different IDs are different entities.
 * Two User objects with the same ID but different emails are the same entity
 * (one is a stale snapshot).
 *
 * <p>This is a fundamental DDD concept. In contrast, Value Objects have no identity —
 * they are defined entirely by their attributes (see {@link ValueObject}).
 *
 * <p>Design decisions:
 * <ul>
 *   <li>UUID as identifier — globally unique without DB coordination, safe for
 *       distributed systems and event streams.</li>
 *   <li>equals/hashCode based solely on ID — consistent across the full entity
 *       lifecycle regardless of attribute changes.</li>
 *   <li>No-arg constructor protected — ORM frameworks (Hibernate) require it,
 *       but domain code must always go through factory methods.</li>
 * </ul>
 */
@Getter
public abstract class Entity {

    private UUID id;

    protected Entity() {
        // Required by JPA/Hibernate — not for direct use
    }

    protected Entity(UUID id) {
        this.id = Objects.requireNonNull(id, "Entity ID cannot be null");
    }

    /**
     * Protected setter to allow AggregateRoot subclasses to set the ID
     * during reconstruction from persistence. Should never be called
     * from domain logic.
     */
    protected void setId(UUID id) {
        this.id = Objects.requireNonNull(id, "Entity ID cannot be null");
    }

    /**
     * Identity equality — two entities are equal if and only if they have
     * the same ID. Attribute changes do not affect identity.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        // getClass() check instead of instanceof — prevents accidental equality
        // between proxy subclasses (Hibernate) and the real entity
        if (getClass() != o.getClass()) return false;
        Entity entity = (Entity) o;
        return Objects.equals(id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "%s{id=%s}".formatted(getClass().getSimpleName(), id);
    }
}
